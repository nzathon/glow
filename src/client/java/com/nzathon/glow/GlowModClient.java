package com.nzathon.glow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import org.lwjgl.glfw.GLFW;

public class GlowModClient implements ClientModInitializer {
    public enum GlowMode {
        BOX_AND_FILL("glow.mode.box_fill"),
        BOX_ONLY("glow.mode.box_only"),
        OFF("glow.mode.off");

        private final String translationKey;

        GlowMode(String translationKey) {
            this.translationKey = translationKey;
        }

        public GlowMode next() {
            GlowMode[] values = values();
            return values[(ordinal() + 1) % values.length];
        }

        public Text label() {
            return Text.translatable(translationKey);
        }
    }

    private static GlowMode currentMode = GlowMode.BOX_AND_FILL;
    private static KeyBinding cycleModeKey;

    @Override
    public void onInitializeClient() {
        cycleModeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.glow.cycle_mode",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (cycleModeKey.wasPressed()) {
                currentMode = currentMode.next();
                if (client.player != null) {
                    client.player.sendMessage(
                        Text.translatable("glow.message.mode", currentMode.label()),
                        true
                    );
                }
            }
        });

        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(GlowModClient::onBeforeDebugRender);
    }

    private static void onBeforeDebugRender(WorldRenderContext context) {
        if (currentMode == GlowMode.OFF) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return;
        }

        float tickProgress = client.getRenderTickCounter().getTickProgress(false);
        Entity cameraEntity = client.getCameraEntity();
        boolean firstPerson = client.options.getPerspective().isFirstPerson();

        for (Entity entity : client.world.getEntities()) {
            if (entity == null || entity.isRemoved()) {
                continue;
            }
            if (entity == cameraEntity && firstPerson) {
                continue;
            }
            if (!client.hasOutline(entity)) {
                continue;
            }

            Vec3d lerped = entity.getLerpedPos(tickProgress);
            Box box = entity.getBoundingBox()
                .offset(
                    lerped.x - entity.getX(),
                    lerped.y - entity.getY(),
                    lerped.z - entity.getZ()
                )
                .expand(0.03);

            int rgb = entity.getTeamColorValue() & 0x00FFFFFF;
            int strokeColor = ColorHelper.withAlpha(240, rgb);
            DrawStyle style = (currentMode == GlowMode.BOX_AND_FILL)
                ? DrawStyle.filledAndStroked(strokeColor, 2.5f, ColorHelper.withAlpha(42, rgb))
                : DrawStyle.stroked(strokeColor, 2.5f);

            GizmoDrawing.box(box, style).ignoreOcclusion();
        }
    }
}
