package de.maxhenkel.status.compatibility;

import com.sakuraryoko.unplugged_afk.api.UnpluggedAfkAPI;
import de.maxhenkel.status.playerstate.Availability;
import de.maxhenkel.status.playerstate.PlayerState;
import de.maxhenkel.status.playerstate.States;
import net.fabricmc.loader.api.FabricLoader;

import java.util.UUID;

public class UnpluggedAfk {

    private static Boolean loaded;

    private static boolean isLoaded() {
        if (loaded == null) {
            loaded = FabricLoader.getInstance().isModLoaded("unplugged_afk");
            if (loaded) {
                try {
                    Class.forName("com.sakuraryoko.unplugged_afk.api.UnpluggedAfkAPI");
                } catch (ClassNotFoundException e) {
                    loaded = false;
                }
            }
        }
        return loaded;
    }

    public static boolean isUnplugged(UUID player) {
        if (!isLoaded()) {
            return false;
        }
        return UnpluggedAfkAPI.isUnplugged(player);
    }

    public static PlayerState createUnpluggedState(UUID player) {
        return new PlayerState(player, Availability.NONE, States.UNPLUGGED, false);
    }

}
