package com.joclient;

/** A value that glides toward a target, independent of frame rate. */
public final class Smooth {
    public float v;
    private long last = System.nanoTime();

    public Smooth(float start) { this.v = start; }

    public float to(float target, float speed) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1_000_000_000f);
        last = now;
        v += (target - v) * (1f - (float) Math.exp(-speed * dt));
        return v;
    }
}
