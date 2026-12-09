package de.maxhenkel.status.gui;

import de.maxhenkel.status.Status;
import de.maxhenkel.status.StatusClient;
import de.maxhenkel.status.playerstate.Availability;
import de.maxhenkel.status.playerstate.States;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class StatusScreen extends StatusScreenBase {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Status.MODID, "textures/gui/gui_status.png");
    private static final Identifier OUTLINE = Identifier.fromNamespaceAndPath(Status.MODID, "textures/icons/outline.png");
    private static final Identifier NO_AVAILABILITY = Identifier.fromNamespaceAndPath(Status.MODID, "textures/icons/no_availability.png");
    private static final Identifier DND = Identifier.fromNamespaceAndPath(Status.MODID, "textures/icons/dnd.png");
    private static final Identifier OPEN = Identifier.fromNamespaceAndPath(Status.MODID, "textures/icons/open.png");
    private static final Identifier NEUTRAL = Identifier.fromNamespaceAndPath(Status.MODID, "textures/icons/neutral.png");
    private static final Identifier RECORDING = Identifier.fromNamespaceAndPath(Status.MODID, "textures/icons/recording.png");
    private static final Identifier STREAMING = Identifier.fromNamespaceAndPath(Status.MODID, "textures/icons/streaming.png");

    public StatusScreen() {
        super(Component.translatable("gui.status.title"), 145, 184);
    }

    @Override
    protected void init() {
        super.init();

        int x = guiLeft + 10 + 20 + 5;
        int y = guiTop + 7 + font.lineHeight + 7;
        int width = 100;
        int height = 20;

        AvailabilityButton none = new AvailabilityButton(x, y, width, height, Component.translatable("message.status.no_availability"), Availability.NONE);
        addRenderableWidget(none);
        y += height + 1;

        AvailabilityButton dnd = new AvailabilityButton(x, y, width, height, Component.translatable("message.status.do_not_disturb"), Availability.DO_NOT_DISTURB);
        addRenderableWidget(dnd);
        y += height + 1;

        AvailabilityButton open = new AvailabilityButton(x, y, width, height, Component.translatable("message.status.open"), Availability.OPEN);
        addRenderableWidget(open);
        y += height + 5;

        StateButton neutral = new StateButton(x, y, width, height, Component.translatable("message.status.neutral"), "");
        addRenderableWidget(neutral);
        y += height + 1;

        StateButton recording = new StateButton(x, y, width, height, Component.translatable("message.status.recording"), States.RECORDING);
        addRenderableWidget(recording);
        y += height + 1;

        StateButton streaming = new StateButton(x, y, width, height, Component.translatable("message.status.streaming"), States.STREAMING);
        addRenderableWidget(streaming);
        y += height + 5;

        BooleanButton noSleep = new BooleanButton(x, y, width, height, Component.translatable("message.status.no_sleep"), () -> StatusClient.STATE_MANAGER.getNoSleep(), () -> {
            StatusClient.STATE_MANAGER.setNoSleep(true);
        });
        addRenderableWidget(noSleep);

        BooleanButton disableNoSleep = new BooleanButton(guiLeft + 8, y, 20, 20, Component.literal("X"), () -> !StatusClient.STATE_MANAGER.getNoSleep(), () -> {
            StatusClient.STATE_MANAGER.setNoSleep(false);
        });
        addRenderableWidget(disableNoSleep);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int i, int j, float f) {
        super.extractBackground(guiGraphics, i, j, f);
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, guiLeft, guiTop, 0, 0, xSize, ySize, 256, 256);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);

        int x = guiLeft + 10;
        int y = guiTop + 7 + font.lineHeight + 7;
        int height = 20;

        renderIcon(guiGraphics, NO_AVAILABILITY, x, y + 2, true);
        y += height + 1;

        renderIcon(guiGraphics, DND, x, y + 2, true);
        y += height + 1;

        renderIcon(guiGraphics, OPEN, x, y + 2, true);
        y += height + 5;

        renderIcon(guiGraphics, NEUTRAL, x, y + 2, false);
        y += height + 1;

        renderIcon(guiGraphics, RECORDING, x, y + 2, false);
        y += height + 1;

        renderIcon(guiGraphics, STREAMING, x, y + 2, false);

        int titleWidth = font.width(getTitle());
        guiGraphics.text(font, getTitle(), guiLeft + (xSize - titleWidth) / 2, guiTop + 7, FONT_COLOR, false);
    }

    private void renderIcon(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y, boolean outline) {
        if (outline) {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, OUTLINE, x - 1, y - 1, 0, 0, 18, 18, 32, 32);
        }
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, 16, 16, 16, 16);
    }

}
