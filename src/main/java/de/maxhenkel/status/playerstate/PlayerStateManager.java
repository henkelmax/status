package de.maxhenkel.status.playerstate;

import de.maxhenkel.status.Status;
import de.maxhenkel.status.compatibility.UnpluggedAfk;
import de.maxhenkel.status.events.PlayerEvents;
import de.maxhenkel.status.net.PlayerStatePacket;
import de.maxhenkel.status.net.PlayerStatesPacket;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerStateManager {

    private final ConcurrentHashMap<UUID, PlayerState> states;

    public PlayerStateManager() {
        states = new ConcurrentHashMap<>();
        ServerPlayerEvents.LEAVE.register(this::onDisconnect);
        ServerPlayerEvents.JOIN.register(this::onJoin);
        PlayerEvents.PLAYER_SLEEP.register(this::onSleep);

        ServerPlayNetworking.registerGlobalReceiver(PlayerStatePacket.PLAYER_STATE, (packet, context) -> {
            ServerPlayer player = context.player();
            PlayerState state = packet.getPlayerState();
            state.setPlayer(player.getUUID());
            states.put(player.getUUID(), state);
            broadcastState(player.level().getServer(), state);
        });
    }

    private void onJoin(ServerPlayer player) {
        // Unplugged AFK sets its state slightly after the JOIN event
        player.level().getServer().schedule(player.level().getServer().wrapRunnable(() -> notifyPlayer(player)));
    }

    private void onDisconnect(ServerPlayer player) {
        removePlayer(player);
    }

    private void onSleep(ServerPlayer player) {
        List<ServerPlayer> noSleepPlayers = getNoSleepPlayers(player.level().getServer());

        if (noSleepPlayers.isEmpty()) {
            return;
        }

        player.connection.send(new ClientboundSetTitleTextPacket(Component.literal(Status.SERVER_CONFIG.noSleepTitle.get())));
        if (noSleepPlayers.size() > 1) {
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(Status.SERVER_CONFIG.noSleepMultipleSubtitle.get())));
        } else {
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(String.format(Status.SERVER_CONFIG.noSleepPlayerSubtitle.get(), noSleepPlayers.get(0).getDisplayName().getString()))));
        }

    }

    private List<ServerPlayer> getNoSleepPlayers(MinecraftServer server) {
        List<ServerPlayer> players = new ArrayList<>();
        for (Map.Entry<UUID, PlayerState> entry : states.entrySet()) {
            if (entry.getValue().isNoSleep()) {
                ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
                if (player != null) {
                    players.add(player);
                }
            }
        }
        return players;
    }

    private void broadcastState(MinecraftServer server, PlayerState state) {
        PlayerStatePacket packet = new PlayerStatePacket(state);
        server.getPlayerList().getPlayers().forEach(p -> ServerPlayNetworking.send(p, packet));
    }

    private void notifyPlayer(ServerPlayer player) {
        PlayerStatesPacket packet = new PlayerStatesPacket(states);
        ServerPlayNetworking.send(player, packet);
        PlayerState state;
        if (UnpluggedAfk.isUnplugged(player.getUUID())) {
            state = UnpluggedAfk.createUnpluggedState(player.getUUID());
            states.put(player.getUUID(), state);
        } else {
            state = new PlayerState(player.getUUID());
        }
        broadcastState(player.level().getServer(), state);
    }

    private void removePlayer(ServerPlayer player) {
        if (UnpluggedAfk.isUnplugged(player.getUUID())) {
            // The state doesn't need to be removed when a player leaves for getting unplugged
            // This also fixes an issue that the player disconnect event is fired after notifyPlayer
            return;
        }
        states.remove(player.getUUID());
        broadcastState(player.level().getServer(), new PlayerState(player.getUUID()));
    }

    @Nullable
    public PlayerState getState(UUID playerUUID) {
        return states.get(playerUUID);
    }

    public Collection<PlayerState> getStates() {
        return states.values();
    }

}
