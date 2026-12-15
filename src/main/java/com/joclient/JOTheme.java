package com.joclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Shared look for every JOClient menu. */
public final class JOTheme {
    public static final String[] STYLE_NAMES = {"Aurora", "Midnight", "Ember"};
    public static final int[] TOP = {0xFF0B0B14, 0xFF05070D, 0xFF140808};
    public static final int[] BOT = {0xFF1A1030, 0xFF0D1626, 0xFF2A1208};
    private static final int[] WTOP = {0xC00B0B14, 0xC005070D, 0xC0140808};
    private static final int[] WBOT = {0xD0161026, 0xD00D1626, 0xD02A1208};
    private static final int[] ORB2 = {0x5B8CFF, 0x3D7BFF, 0xFFB347};

    public static int style() {
        return Math.max(0, Math.min(STYLE_NAMES.length - 1, JOConfig.get().bgStyle));
    }

    public static void drawBackground(DrawContext c, int w, int h) {
        MinecraftClient mc = MinecraftClient.getInstance();
        JOConfig cfg = JOConfig.get();
        int st = style();
        if (mc.world != null) {
            c.fillGradient(0, 0, w, h, WTOP[st], WBOT[st]);
            return;
        }
        c.fillGradient(0, 0, w, h, TOP[st], BOT[st]);
        if (!cfg.animated) return;

        double t = (System.currentTimeMillis() % 3_600_000L) / 1000.0;
        orb(c, (int) (w * 0.25 + Math.sin(t * 0.30) * w * 0.08), (int) (h * 0.35 + Math.cos(t * 0.25) * h * 0.08), Math.max(40, h / 4), cfg.accent);
        orb(c, (int) (w * 0.75 + Math.cos(t * 0.22) * w * 0.07), (int) (h * 0.65 + Math.sin(t * 0.28) * h * 0.08), Math.max(50, h / 3), ORB2[st]);

        for (int i = 0; i < 40; i++) {
            double sx = ((i * 0.6180339) % 1.0) * w;
            double speed = 6 + (i % 7) * 3;
            double y = h - ((t * speed + i * 37.0) % (h + 20.0));
            double x = sx + Math.sin(t * 0.5 + i) * 8;
            int size = 1 + (i % 3);
            int alpha = 0x30 + (i % 4) * 0x10;
            c.fill((int) x, (int) y, (int) x + size, (int) y + size, (alpha << 24) | 0xFFFFFF);
        }
    }

    private static void orb(DrawContext c, int cx, int cy, int r, int rgb) {
        int col = (0x14 << 24) | (rgb & 0xFFFFFF);
        for (int layer = 0; layer < 3; layer++) {
            int rr = r - layer * r / 4;
            for (int dy = -rr; dy < rr; dy += 2) {
                int half = (int) Math.sqrt((double) rr * rr - (double) dy * dy);
                c.fill(cx - half, cy + dy, cx + half, cy + dy + 2, col);
            }
        }
    }
}
