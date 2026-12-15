package com.joclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.Map;
import java.util.WeakHashMap;

public class JOClient implements ClientModInitializer {
    public static KeyBinding openSettings;
    private static final Map<Screen, Long> OPENED = new WeakHashMap<>();

    @Override
    public void onInitializeClient() {
        JOConfig.get();
        openSettings = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.joclient.settings", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.joclient"));

        HudRenderCallback.EVENT.register(HudRenderer::render);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            CpsTracker.tick(mc);

            // fallback in case a vanilla title screen slipped through
            if (mc.currentScreen != null && mc.currentScreen.getClass() == TitleScreen.class) {
                mc.setScreen(new JOTitleScreen());
                return;
            }
            while (openSettings.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new SettingsScreen(null));
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            OPENED.putIfAbsent(screen, System.nanoTime());

            // every screen fades in
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                Long o = OPENED.get(s);
                if (o == null || !JOConfig.get().animated) return;
                float p = (System.nanoTime() - o) / 2.2e8f;
                if (p >= 1f) return;
                int a = (int) ((1f - Anim.easeOut(p)) * 0xB0);
                if (a > 3) ctx.fill(0, 0, s.width, s.height, a << 24);
            });
        });
    }
}
