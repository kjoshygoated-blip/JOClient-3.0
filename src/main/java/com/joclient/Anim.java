package com.joclient;

import java.util.Map;
import java.util.WeakHashMap;

public final class Anim {
    private static final Map<Object, Smooth> WIDGETS = new WeakHashMap<>();

    /** One Smooth per widget instance. */
    public static Smooth of(Object key) {
        return WIDGETS.computeIfAbsent(key, k -> new Smooth(0));
    }

    public static float clamp01(float v) { return v < 0 ? 0 : Math.min(1f, v); }

    public static float easeOut(float t) {
        float u = 1f - clamp01(t);
        return 1f - u * u * u;
    }

    private static int ch(int a, int b, float t, int shift) {
        int x = (a >>> shift) & 255, y = (b >>> shift) & 255;
        return (int) (x + (y - x) * t) & 255;
    }

    public static int mix(int a, int b, float t) {
        t = clamp01(t);
        return (ch(a, b, t, 24) << 24) | (ch(a, b, t, 16) << 16) | (ch(a, b, t, 8) << 8) | ch(a, b, t, 0);
    }

    public static int alpha(int rgb, int a) {
        return (Math.max(0, Math.min(255, a)) << 24) | (rgb & 0xFFFFFF);
    }

    public static int scaleAlpha(int argb, float f) {
        int a = (int) (((argb >>> 24) & 255) * clamp01(f));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    /** Text colors with alpha below 4 render opaque in Minecraft, so clamp. */
    public static int fadeText(int argb, float f) {
        int a = Math.max(4, (int) (((argb >>> 24) & 255) * clamp01(f)));
        return (a << 24) | (argb & 0xFFFFFF);
    }
}
