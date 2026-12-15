package com.joclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.font.TextRenderer;

import java.util.ArrayList;
import java.util.List;

public final class HudRenderer {
    public static int lastW = 80, lastH = 40; // on-screen size (scaled), used for dragging

    private static final int BG = 0xB0121218;
    private static final int KEY_BG = 0x90121218;

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        JOConfig c = JOConfig.get();
        if (mc.player == null || !c.enabled) return;
        if (mc.options.hudHidden && !(mc.currentScreen instanceof SettingsScreen)) return;

        TextRenderer tr = mc.textRenderer;
        int accent = Draw.argb(c.accent);

        List<String[]> lines = new ArrayList<>();
        if (c.showFps) lines.add(new String[]{"FPS", String.valueOf(mc.getCurrentFps())});
        if (c.showCps) lines.add(new String[]{"CPS", CpsTracker.left() + " | " + CpsTracker.right()});
        if (c.showCoords) {
            lines.add(new String[]{"XYZ", String.format("%.0f, %.0f, %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ())});
        }

        ctx.getMatrices().push();
        ctx.getMatrices().translate(c.x, c.y, 0);
        ctx.getMatrices().scale(c.scale, c.scale, 1f);

        int totalW = 0, y = 0;

        if (!lines.isEmpty()) {
            int w = 0;
            for (String[] l : lines) w = Math.max(w, tr.getWidth(l[0] + "  " + l[1]));
            w += 12;
            int h = lines.size() * 11 + 6;
            Draw.rrect(ctx, 0, 0, w, h, BG);
            ctx.fill(0, 3, 2, h - 3, accent);
            int ty = 4;
            for (String[] l : lines) {
                ctx.drawText(tr, l[0], 7, ty, accent, true);
                ctx.drawText(tr, l[1], 7 + tr.getWidth(l[0] + "  "), ty, 0xFFFFFFFF, true);
                ty += 11;
            }
            totalW = w;
            y = h + 4;
        }

        if (c.showKeys) {
            int k = 20, g = 2;
            key(ctx, tr, g + k, y, k, k, "W", mc.options.forwardKey.isPressed(), accent);
            key(ctx, tr, 0, y + k + g, k, k, "A", mc.options.leftKey.isPressed(), accent);
            key(ctx, tr, k + g, y + k + g, k, k, "S", mc.options.backKey.isPressed(), accent);
            key(ctx, tr, 2 * (k + g), y + k + g, k, k, "D", mc.options.rightKey.isPressed(), accent);
            int bw = (3 * k + 2 * g - g) / 2;
            key(ctx, tr, 0, y + 2 * (k + g), bw, k, "LMB", CpsTracker.leftDown(), accent);
            key(ctx, tr, bw + g, y + 2 * (k + g), 3 * k + 2 * g - bw - g, k, "RMB", CpsTracker.rightDown(), accent);
            key(ctx, tr, 0, y + 3 * (k + g), 3 * k + 2 * g, 12, "", mc.options.jumpKey.isPressed(), accent);
            totalW = Math.max(totalW, 3 * k + 2 * g);
            y += 3 * (k + g) + 12;
        }

        ctx.getMatrices().pop();
        lastW = Math.max(20, (int) (totalW * c.scale));
        lastH = Math.max(12, (int) (y * c.scale));
    }

    private static void key(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, String label, boolean down, int accent) {
        Draw.rrect(ctx, x, y, w, h, down ? (accent & 0x00FFFFFF) | 0xCC000000 : KEY_BG);
        if (label.isEmpty()) {
            ctx.fill(x + 8, y + h / 2, x + w - 8, y + h / 2 + 1, down ? 0xFF111111 : 0xFFAAAAAA);
        } else {
            ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2, down ? 0xFF111111 : 0xFFFFFFFF, false);
        }
    }
}
