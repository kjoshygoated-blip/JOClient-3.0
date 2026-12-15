package com.joclient;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;

public class SettingsScreen extends Screen {
    private static final String[] PAGES = {"HUD", "Preferences", "Themes"};
    private static final String[] COLOR_NAMES = {"Violet", "Blue", "Mint", "Rose", "Amber", "White"};

    private static final class Hit {
        int x, y, w, h;
        Runnable click = () -> {};
        DoubleConsumer drag;
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private record Mod(String name, String icon, BooleanSupplier get, Runnable toggle) {}

    private final Screen parent;
    private final long start = System.nanoTime();
    private final Map<String, Smooth> sm = new HashMap<>();
    private final List<Hit> hits = new ArrayList<>();
    private Hit activeDrag;
    private boolean dragHud, editMode, bgDrawn;
    private int page = 0;

    public SettingsScreen(Screen parent) {
        super(Text.literal("JOClient Settings"));
        this.parent = parent;
    }

    private Smooth s(String key, float init) { return sm.computeIfAbsent(key, k -> new Smooth(init)); }

    private Hit hit(int x, int y, int w, int h, Runnable click) {
        Hit hh = new Hit();
        hh.x = x; hh.y = y; hh.w = w; hh.h = h; hh.click = click;
        hits.add(hh);
        return hh;
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // ---------- background

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        bgDrawn = true;
        if (editMode) ctx.fill(0, 0, width, height, 0x30000000);
        else super.renderBackground(ctx, mx, my, delta);
    }

    // ---------- main render

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        hits.clear();
        if (!bgDrawn) renderBackground(ctx, mx, my, delta);
        JOConfig cfg = JOConfig.get();
        int rgb = cfg.accent, accent = Draw.argb(rgb);
        TextRenderer tr = textRenderer;

        if (editMode) {
            renderEdit(ctx, mx, my, rgb, accent);
            bgDrawn = false;
            return;
        }

        float open = Anim.easeOut((System.nanoTime() - start) / 3.2e8f);
        int ww = Math.min(width - 20, 480), wh = Math.min(height - 20, 280);
        int wx = (width - ww) / 2, wy = (height - wh) / 2;
        int sw = 118;

        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, (1 - open) * 12, 0);

        Draw.glass(ctx, wx, wy, ww, wh, 0x30FFFFFF, 0xE8121220);
        ctx.fill(wx + 4, wy + 1, wx + sw, wy + wh - 1, 0x44000000);
        ctx.fill(wx + sw, wy + 6, wx + sw + 1, wy + wh - 6, 0x22FFFFFF);
        ctx.fill(wx + 3, wy, wx + ww - 3, wy + 2, accent);

        // ---- sidebar
        int sx = wx + 10, sy = wy + 12;
        ctx.drawText(tr, "JO", sx, sy, accent, true);
        ctx.drawText(tr, "Client", sx + tr.getWidth("JO"), sy, 0xFFFFFFFF, true);

        boolean inWorld = client.world != null;
        nav(ctx, "Edit HUD", sx, sy + 16, sw - 20, 18, false, true, inWorld, "edit", mx, my, () -> editMode = true);

        int ny = sy + 46;
        ctx.drawText(tr, "MODS & OPTIONS", sx, ny, 0xFF5A5A6E, false);
        ny += 12;
        for (int i = 0; i < 2; i++) {
            final int pi = i;
            nav(ctx, PAGES[i], sx - 2, ny, sw - 16, 18, page == i, false, true, "p" + i, mx, my, () -> page = pi);
            ny += 20;
        }
        ny += 6;
        ctx.drawText(tr, "PERSONALIZATION", sx, ny, 0xFF5A5A6E, false);
        ny += 12;
        nav(ctx, PAGES[2], sx - 2, ny, sw - 16, 18, page == 2, false, true, "p2", mx, my, () -> page = 2);

        // player footer
        int fy = wy + wh - 26;
        ctx.fill(wx + 8, fy - 4, wx + sw - 8, fy - 3, 0x22FFFFFF);
        PlayerSkinDrawer.draw(ctx, client.getSkinProvider().getSkinTextures(client.getGameProfile()), sx, fy, 14);
        ctx.drawText(tr, client.getSession().getUsername(), sx + 19, fy + 1, 0xFFE0E0F0, false);
        ctx.drawText(tr, "JOClient v1.0.0", sx + 19, fy + 11, 0xFF6A6A7A, false);

        // ---- content
        int cx0 = wx + sw + 14, cw = ww - sw - 28, cy0 = wy + 14;
        ctx.drawText(tr, PAGES[page], cx0, cy0, 0xFFFFFFFF, true);
        ctx.fill(cx0, cy0 + 11, cx0 + tr.getWidth(PAGES[page]), cy0 + 12, accent);

        if (page == 0) renderHud(ctx, cfg, cx0, cy0, cw, mx, my, rgb, accent);
        else if (page == 1) renderPrefs(ctx, cfg, cx0, cy0, cw, mx, my, rgb, accent);
        else renderThemes(ctx, cfg, cx0, cy0, cw, mx, my, rgb, accent);

        ctx.getMatrices().pop();
        bgDrawn = false;
    }

    // ---------- pages

    private void renderHud(DrawContext ctx, JOConfig c, int x, int y, int w, int mx, int my, int rgb, int accent) {
        TextRenderer tr = textRenderer;
        ctx.drawText(tr, "Click a module to turn it on or off", x, y + 18, 0xFF6A6A7A, false);
        toggleSwitch(ctx, x + w - 26, y - 1, c.enabled, "master");
        String en = "HUD";
        ctx.drawText(tr, en, x + w - 26 - 6 - tr.getWidth(en), y + 1, 0xFFB8B8C8, false);
        hit(x + w - 60, y - 3, 60, 16, () -> c.enabled = !c.enabled);

        List<Mod> mods = List.of(
                new Mod("FPS", "FPS", () -> c.showFps, () -> c.showFps = !c.showFps),
                new Mod("CPS", "CPS", () -> c.showCps, () -> c.showCps = !c.showCps),
                new Mod("Coordinates", "XYZ", () -> c.showCoords, () -> c.showCoords = !c.showCoords),
                new Mod("Keystrokes", "WASD", () -> c.showKeys, () -> c.showKeys = !c.showKeys),
                new Mod("Bars & Hotbar", "HP", () -> c.customBars, () -> c.customBars = !c.customBars));

        int gap = 8, cols = 3, tw = (w - gap * (cols - 1)) / cols, th = 62;
        int gy = y + 34;
        for (int i = 0; i < mods.size(); i++) {
            Mod m = mods.get(i);
            int tx = x + (i % cols) * (tw + gap), ty = gy + (i / cols) * (th + gap);
            tile(ctx, tx, ty, tw, th, m.name(), m.icon(), m.get().getAsBoolean(), "m" + i, mx, my, rgb, accent, m.toggle());
        }
    }

    private void renderPrefs(DrawContext ctx, JOConfig c, int x, int y, int w, int mx, int my, int rgb, int accent) {
        int ry = y + 22;
        row(ctx, "Animated menus", "Moving background, fades and slides", x, ry, w, c.animated, "r0", mx, my, () -> c.animated = !c.animated);
        ry += 30;
        row(ctx, "Custom bars and hotbar", "JOClient health, hunger, armor, XP", x, ry, w, c.customBars, "r1", mx, my, () -> c.customBars = !c.customBars);
        ry += 30;
        row(ctx, "HUD enabled", "Master switch for every HUD module", x, ry, w, c.enabled, "r2", mx, my, () -> c.enabled = !c.enabled);
        ry += 30;

        TextRenderer tr = textRenderer;
        Draw.glass(ctx, x, ry, w, 34, 0x22FFFFFF, 0x90161624);
        ctx.drawText(tr, "HUD scale", x + 10, ry + 5, 0xFFFFFFFF, false);
        String sv = String.format("%.2fx", c.scale);
        ctx.drawText(tr, sv, x + w - 10 - tr.getWidth(sv), ry + 5, 0xFF8A8A99, false);
        int tx = x + 10, tw = w - 20, ty = ry + 21;
        Draw.rrect(ctx, tx, ty, tw, 4, 0xFF3A3A48);
        float t = (c.scale - 0.5f) / 1.5f;
        Draw.rrect(ctx, tx, ty, Math.max(4, (int) (tw * t)), 4, accent);
        Draw.rrect(ctx, tx + (int) (tw * t) - 4, ty - 3, 8, 10, 0xFFFFFFFF);
        Hit h = hit(tx - 4, ty - 6, tw + 8, 16, () -> {});
        h.drag = mxx -> {
            float v = (float) ((mxx - tx) / tw);
            v = Math.max(0f, Math.min(1f, v));
            c.scale = Math.round((0.5f + v * 1.5f) * 20f) / 20f;
        };
    }

    private void renderThemes(DrawContext ctx, JOConfig c, int x, int y, int w, int mx, int my, int rgb, int accent) {
        TextRenderer tr = textRenderer;
        ctx.drawText(tr, "Accent color", x, y + 20, 0xFF8A8A99, false);
        int n = JOConfig.PRESETS.length, gap = 6, tw = (w - gap * (n - 1)) / n, ty = y + 32;
        for (int i = 0; i < n; i++) {
            final int pi = i;
            int tx = x + i * (tw + gap);
            boolean hov = inside(mx, my, tx, ty, tw, 40);
            float hv = s("sw" + i, 0).to(hov ? 1f : 0f, 14f);
            int ly = ty - (int) (2 * hv);
            boolean sel = JOConfig.PRESETS[i] == c.accent;
            if (sel) Draw.rrect(ctx, tx - 1, ly - 1, tw + 2, 30, 0xFFFFFFFF);
            Draw.rrect(ctx, tx, ly, tw, 28, Draw.argb(JOConfig.PRESETS[i]));
            String nm = COLOR_NAMES[i];
            ctx.drawText(tr, nm, tx + (tw - tr.getWidth(nm)) / 2, ty + 32, sel ? 0xFFFFFFFF : 0xFF8A8A99, false);
            hit(tx, ty - 2, tw, 42, () -> c.accent = JOConfig.PRESETS[pi]);
        }

        int by = ty + 54;
        ctx.drawText(tr, "Menu background", x, by - 2, 0xFF8A8A99, false);
        int bn = JOTheme.STYLE_NAMES.length, bg = 8, bw = (w - bg * (bn - 1)) / bn, bh = 54;
        for (int i = 0; i < bn; i++) {
            final int pi = i;
            int bx = x + i * (bw + bg), byy = by + 10;
            boolean hov = inside(mx, my, bx, byy, bw, bh);
            float hv = s("bg" + i, 0).to(hov ? 1f : 0f, 14f);
            boolean sel = c.bgStyle == i;
            int ly = byy - (int) (2 * hv);
            Draw.glass(ctx, bx, ly, bw, bh, sel ? accent : Anim.mix(0x30FFFFFF, Anim.alpha(rgb, 0xA0), hv), 0xFF101018);
            ctx.fillGradient(bx + 2, ly + 2, bx + bw - 2, ly + bh - 16, JOTheme.TOP[i], JOTheme.BOT[i]);
            ctx.fill(bx + bw / 3, ly + 10, bx + bw / 3 + 10, ly + 20, Anim.alpha(rgb, 0x55));
            ctx.fill(bx + bw - bw / 3, ly + 20, bx + bw - bw / 3 + 14, ly + 32, Anim.alpha(rgb, 0x30));
            ctx.fill(bx + 2, ly + bh - 16, bx + bw - 2, ly + bh - 2, sel ? accent : 0xFF3A3A48);
            ctx.drawCenteredTextWithShadow(tr, JOTheme.STYLE_NAMES[i], bx + bw / 2, ly + bh - 13, 0xFFFFFFFF);
            hit(bx, byy - 2, bw, bh + 2, () -> c.bgStyle = pi);
        }
    }

    // ---------- edit HUD mode

    private void renderEdit(DrawContext ctx, int mx, int my, int rgb, int accent) {
        TextRenderer tr = textRenderer;
        JOConfig c = JOConfig.get();
        String msg = "Drag the HUD to move it  -  scroll to resize";
        int bw = tr.getWidth(msg) + 20;
        Draw.glass(ctx, (width - bw) / 2, 8, bw, 18, 0x30FFFFFF, 0xD0121220);
        ctx.drawText(tr, msg, (width - bw) / 2 + 10, 13, 0xFFE0E0F0, false);

        int dw = 56, dx = (width - dw) / 2, dy = 30;
        boolean hov = inside(mx, my, dx, dy, dw, 16);
        float hv = s("done", 0).to(hov ? 1f : 0f, 14f);
        Draw.glass(ctx, dx, dy, dw, 16, Anim.alpha(rgb, 0xA0), Anim.mix(Anim.alpha(rgb, 0xB0), accent, hv));
        ctx.drawCenteredTextWithShadow(tr, "Done", dx + dw / 2, dy + 4, 0xFFFFFFFF);
        hit(dx, dy, dw, 16, () -> editMode = false);

        ctx.drawBorder(c.x - 2, c.y - 2, HudRenderer.lastW + 4, HudRenderer.lastH + 4, accent);
        String sc = String.format("%.2fx", c.scale);
        ctx.drawText(tr, sc, c.x, Math.max(2, c.y - 12), accent, true);
    }

    // ---------- widgets

    private void nav(DrawContext ctx, String label, int x, int y, int w, int h, boolean selected, boolean primary,
                     boolean enabled, String key, int mx, int my, Runnable click) {
        int rgb = JOConfig.get().accent, accent = Draw.argb(rgb);
        boolean hov = enabled && inside(mx, my, x, y, w, h);
        float hv = s("nav:" + key, 0).to(hov ? 1f : 0f, 14f);
        float sel = s("sel:" + key, selected ? 1 : 0).to(selected ? 1f : 0f, 14f);

        if (primary) {
            int bg = enabled ? Anim.mix(Anim.alpha(rgb, 0xC0), accent, hv) : 0x60404050;
            Draw.rrect(ctx, x, y, w, h, bg);
        } else {
            int a = (int) (0x50 * sel + 0x28 * hv);
            if (a > 2) Draw.rrect(ctx, x, y, w, h, Anim.alpha(selected ? rgb : 0xFFFFFF, a));
            if (sel > 0.05f) ctx.fill(x, y + 3, x + 2, y + h - 3, Anim.scaleAlpha(accent, sel));
        }
        int tc = !enabled ? 0xFF777788 : primary ? 0xFFFFFFFF : Anim.mix(0xFFB8B8C8, 0xFFFFFFFF, Math.max(hv, sel));
        int tw = textRenderer.getWidth(label);
        int tx = primary ? x + (w - tw) / 2 : x + 8 + (int) (2 * hv);
        ctx.drawText(textRenderer, label, tx, y + (h - 8) / 2, tc, primary);
        if (enabled) hit(x, y, w, h, click);
    }

    private void tile(DrawContext ctx, int x, int y, int w, int h, String name, String icon, boolean on, String key,
                      int mx, int my, int rgb, int accent, Runnable click) {
        boolean hov = inside(mx, my, x, y, w, h);
        float hv = s("tile:" + key, 0).to(hov ? 1f : 0f, 14f);
        float k = s("on:" + key, on ? 1 : 0).to(on ? 1f : 0f, 14f);
        int ly = y - (int) (2 * hv);

        Draw.glass(ctx, x, ly, w, h, Anim.mix(0x30FFFFFF, Anim.alpha(rgb, 0xB0), hv), 0xB0161624);

        ctx.getMatrices().push();
        ctx.getMatrices().translate(x + w / 2f, ly + (h - 14) / 2f - 4f, 0f);
        ctx.getMatrices().scale(1.6f, 1.6f, 1f);
        ctx.drawText(textRenderer, icon, -textRenderer.getWidth(icon) / 2, 0, Anim.mix(0xFF6A6A7A, accent, k), true);
        ctx.getMatrices().pop();

        ctx.fill(x + 1, ly + h - 15, x + w - 1, ly + h - 1, Anim.mix(0xFF3A3A48, accent, k));
        ctx.drawCenteredTextWithShadow(textRenderer, name, x + w / 2, ly + h - 12, 0xFFFFFFFF);
        hit(x, ly, w, h, click);
    }

    private void row(DrawContext ctx, String label, String desc, int x, int y, int w, boolean on, String key,
                     int mx, int my, Runnable toggle) {
        int rgb = JOConfig.get().accent;
        boolean hov = inside(mx, my, x, y, w, 26);
        float hv = s("row:" + key, 0).to(hov ? 1f : 0f, 14f);
        Draw.glass(ctx, x, y, w, 26, Anim.mix(0x22FFFFFF, Anim.alpha(rgb, 0x90), hv), Anim.mix(0x90161624, 0xB0202034, hv));
        ctx.drawText(textRenderer, label, x + 10, y + 5, 0xFFFFFFFF, false);
        ctx.drawText(textRenderer, desc, x + 10, y + 15, 0xFF6A6A7A, false);
        toggleSwitch(ctx, x + w - 36, y + 7, on, "sw:" + key);
        hit(x, y, w, 26, toggle);
    }

    private void toggleSwitch(DrawContext ctx, int x, int y, boolean on, String key) {
        int accent = Draw.argb(JOConfig.get().accent);
        float k = s(key, on ? 1 : 0).to(on ? 1f : 0f, 16f);
        Draw.rrect(ctx, x, y, 26, 12, Anim.mix(0xFF3A3A48, accent, k));
        Draw.rrect(ctx, x + 1 + (int) (14 * k), y + 1, 10, 10, 0xFFFFFFFF);
    }

    // ---------- input

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.in(mx, my)) {
                Draw.click();
                h.click.run();
                if (h.drag != null) { activeDrag = h; h.drag.accept(mx); }
                return true;
            }
        }
        JOConfig c = JOConfig.get();
        if (editMode && inside((int) mx, (int) my, c.x, c.y, HudRenderer.lastW, HudRenderer.lastH)) {
            dragHud = true;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (activeDrag != null && activeDrag.drag != null) { activeDrag.drag.accept(mx); return true; }
        if (dragHud) {
            JOConfig c = JOConfig.get();
            c.x = (int) Math.max(0, Math.min(width - 10, c.x + dx));
            c.y = (int) Math.max(0, Math.min(height - 10, c.y + dy));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        activeDrag = null;
        dragHud = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hAmount, double vAmount) {
        if (editMode) {
            JOConfig c = JOConfig.get();
            c.scale = Math.max(0.5f, Math.min(2f, Math.round((c.scale + (float) vAmount * 0.05f) * 20f) / 20f));
            return true;
        }
        return super.mouseScrolled(mx, my, hAmount, vAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (editMode && (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT)) {
            editMode = false;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        JOConfig.get().save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
