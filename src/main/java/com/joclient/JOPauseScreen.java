package com.joclient;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/** JOClient's Esc menu: avatar card, quick toggles, and the vanilla actions in a themed layout. */
public class JOPauseScreen extends Screen {
    private static final int TOP = 22, BOT = 16;

    private static final class Item {
        final String label;
        final Runnable action;
        boolean primary, danger, enabled = true;
        int x, y, w, h;
        final Smooth hov = new Smooth(0);
        Item(String label, Runnable action) { this.label = label; this.action = action; }
    }

    private static final class Chip {
        final String label;
        final BooleanSupplier get;
        final Runnable toggle;
        int x, y, w, h;
        final Smooth hov = new Smooth(0);
        final Smooth on;
        Chip(String label, BooleanSupplier get, Runnable toggle) {
            this.label = label; this.get = get; this.toggle = toggle;
            this.on = new Smooth(get.getAsBoolean() ? 1 : 0);
        }
    }

    private final long start = System.nanoTime();
    private final List<List<Item>> rows = new ArrayList<>();
    private final List<Chip> chips = new ArrayList<>();
    private GameMenuScreen vanilla;
    private boolean bgDrawn;
    private int avX, avW, rx, rw, py, ph;

    public JOPauseScreen() {
        super(Text.literal("Game Menu"));
    }

    // ---------- setup

    @Override
    protected void init() {
        rows.clear();
        chips.clear();

        // Build a hidden vanilla pause screen so every action behaves exactly like vanilla.
        vanilla = new GameMenuScreen(true);
        vanilla.init(client, width, height);

        Item resume = new Item("Resume", this::close);
        resume.primary = true;
        Item jo = new Item("JOClient Settings", () -> client.setScreen(new SettingsScreen(this)));
        Item dc = mirror("menu.returnToMenu", "menu.disconnect");
        if (dc != null) dc.danger = true;

        rows.add(pack(resume));
        rows.add(pack(mirror("menu.options"), jo));
        rows.add(pack(mirror("gui.advancements"), mirror("gui.stats")));
        rows.add(pack(mirror("menu.shareToLan")));
        rows.add(pack(dc));
        rows.removeIf(List::isEmpty);

        chips.add(new Chip("HUD", () -> JOConfig.get().enabled, () -> { JOConfig c = JOConfig.get(); c.enabled = !c.enabled; }));
        chips.add(new Chip("Bars", () -> JOConfig.get().customBars, () -> { JOConfig c = JOConfig.get(); c.customBars = !c.customBars; }));
        chips.add(new Chip("Animations", () -> JOConfig.get().animated, () -> { JOConfig c = JOConfig.get(); c.animated = !c.animated; }));

        layout();
    }

    private static List<Item> pack(Item... items) {
        return new ArrayList<>(Arrays.stream(items).filter(Objects::nonNull).toList());
    }

    private ClickableWidget find(String... keys) {
        for (Element e : vanilla.children()) {
            if (e instanceof ClickableWidget w && w.getMessage().getContent() instanceof TranslatableTextContent t) {
                for (String k : keys) if (t.getKey().equals(k)) return w;
            }
        }
        return null;
    }

    private Item mirror(String... keys) {
        ClickableWidget w = find(keys);
        if (w == null) return null;
        Item it = new Item(w.getMessage().getString(), () -> { if (w.active) w.onClick(0, 0); });
        it.enabled = w.active;
        return it;
    }

    private int rowH(List<Item> row, int unit, int big) {
        Item f = row.get(0);
        return (f.primary || f.danger) ? big : unit;
    }

    private int heightOf(int unit, int big, int chipH) {
        int h = 10 + 14 + chipH + 4 + 6;
        for (List<Item> r : rows) h += rowH(r, unit, big) + 4;
        return h;
    }

    private void layout() {
        boolean avatar = width >= 400;
        avW = avatar ? 150 : 0;
        int gap = avatar ? 10 : 0;
        rw = 210;
        avX = (width - (avW + gap + rw)) / 2;
        rx = avX + avW + gap;

        int avail = height - TOP - BOT - 8;
        int unit = 22, big = 24, chipH = 16;
        ph = heightOf(unit, big, chipH);
        if (ph > avail) { unit = 17; big = 19; chipH = 13; ph = heightOf(unit, big, chipH); }
        py = TOP + 4 + Math.max(0, (avail - ph) / 2);

        int ix = rx + 10, iw = rw - 20;
        int y = py + 10 + 14;
        for (int r = 0; r < rows.size(); r++) {
            List<Item> row = rows.get(r);
            int rh = rowH(row, unit, big), n = row.size(), w = (iw - (n - 1) * 4) / n;
            for (int i = 0; i < n; i++) {
                Item it = row.get(i);
                it.x = ix + i * (w + 4); it.y = y; it.w = w; it.h = rh;
            }
            y += rh + 4;
            if (r == 0) {
                int n2 = chips.size(), cw = (iw - (n2 - 1) * 4) / n2;
                for (int i = 0; i < n2; i++) {
                    Chip c = chips.get(i);
                    c.x = ix + i * (cw + 4); c.y = y; c.w = cw; c.h = chipH;
                }
                y += chipH + 4;
            }
        }
    }

    // ---------- drawing

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        bgDrawn = true;
        super.renderBackground(ctx, mx, my, delta);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        if (!bgDrawn) renderBackground(ctx, mx, my, delta);

        float t = (System.nanoTime() - start) / 1_000_000_000f;
        TextRenderer tr = textRenderer;
        JOConfig cfg = JOConfig.get();
        int rgb = cfg.accent, accent = Draw.argb(rgb);

        // top bar
        ctx.fill(0, 0, width, TOP, 0xC00A0A12);
        ctx.fill(0, TOP - 1, width, TOP, Anim.alpha(rgb, 0x60));
        ctx.drawText(tr, "JO", 10, 7, accent, true);
        ctx.drawText(tr, "Client", 10 + tr.getWidth("JO"), 7, 0xFFFFFFFF, true);
        ctx.drawText(tr, "|  Paused", 10 + tr.getWidth("JOClient "), 7, 0xFF8A8A99, false);
        ServerInfo si = client.getCurrentServerEntry();
        String where = client.isInSingleplayer() ? "Singleplayer" : (si != null ? si.address : "Multiplayer");
        String right = where + "   " + client.getCurrentFps() + " FPS";
        ctx.drawText(tr, right, width - 10 - tr.getWidth(right), 7, 0xFFC8C8D8, false);

        // bottom bar
        ctx.fill(0, height - BOT, width, height, 0xC00A0A12);
        ctx.drawText(tr, "Esc  Resume", 10, height - BOT + 4, 0xFF6A6A7A, false);
        String ver = "Minecraft 1.21.4  |  Fabric";
        ctx.drawText(tr, ver, width - 10 - tr.getWidth(ver), height - BOT + 4, 0xFF6A6A7A, false);

        // cards
        float p = Anim.easeOut(t / 0.45f);
        if (avW > 0) drawAvatar(ctx, avX + (int) ((1 - p) * -26), mx, my, accent, rgb);

        int ox = (int) ((1 - p) * 26);
        Draw.glass(ctx, rx + ox, py, rw, ph, 0x30FFFFFF, 0xB0141420);
        ctx.drawText(tr, "GAME MENU", rx + 12 + ox, py + 9, Anim.fadeText(0xFF8A8A99, p), false);
        ctx.fill(rx + 12 + ox + tr.getWidth("GAME MENU") + 6, py + 13, rx + rw - 12 + ox, py + 14, Anim.alpha(rgb, 0x40));

        int idx = 0;
        for (int r = 0; r < rows.size(); r++) {
            for (Item it : rows.get(r)) drawItem(ctx, it, mx, my, t, idx++, rgb, accent);
            if (r == 0) for (Chip c : chips) drawChip(ctx, c, mx, my, t, rgb, accent);
        }

        bgDrawn = false;
    }

    private void drawAvatar(DrawContext ctx, int x, int mx, int my, int accent, int rgb) {
        TextRenderer tr = textRenderer;
        Draw.glass(ctx, x, py, avW, ph, 0x30FFFFFF, 0xA0101018);
        int y1 = py + 6, y2 = py + ph - 44;
        if (client.player != null) {
            InventoryScreen.drawEntity(ctx, x + 6, y1, x + avW - 6, y2, (int) ((y2 - y1) * 0.44f), 0.0625f, mx, my, client.player);
        }
        ctx.fill(x + 12, py + ph - 42, x + avW - 12, py + ph - 41, Anim.alpha(rgb, 0x40));

        String name = client.getSession().getUsername();
        int nameW = tr.getWidth(name), total = 14 + 4 + nameW;
        int sx = x + (avW - total) / 2;
        if (client.player != null) {
            SkinTextures skin = client.player.getSkinTextures();
            PlayerSkinDrawer.draw(ctx, skin, sx, py + ph - 36, 12);
        }
        ctx.drawText(tr, name, sx + 18, py + ph - 34, accent, true);

        ServerInfo si = client.getCurrentServerEntry();
        String info = client.isInSingleplayer() ? "Singleplayer" : (si != null ? si.address : "Multiplayer");
        ctx.drawText(tr, info, x + (avW - tr.getWidth(info)) / 2, py + ph - 20, 0xFF6A6A7A, false);
    }

    private void drawItem(DrawContext ctx, Item it, int mx, int my, float t, int idx, int rgb, int accent) {
        float p = Anim.easeOut((t - (0.1f + 0.05f * idx)) / 0.4f);
        int xo = (int) ((1 - p) * 24);
        boolean hover = it.enabled && mx >= it.x && mx < it.x + it.w && my >= it.y && my < it.y + it.h;
        float hv = it.hov.to(hover ? 1f : 0f, 14f);

        int x = it.x + xo, y = it.y;
        int border, fill;
        if (it.primary) {
            border = Anim.alpha(rgb, 0x90);
            fill = Anim.mix(Anim.alpha(rgb, 0xB0), accent, hv);
        } else if (it.danger) {
            border = 0x40FF6B6B;
            fill = Anim.mix(0xB0261418, 0xE04A1A20, hv);
        } else {
            border = Anim.mix(0x28FFFFFF, Anim.alpha(rgb, 0x90), hv);
            fill = Anim.mix(0xB0181826, 0xD0262640, hv);
        }
        if (!it.enabled) { border = 0x18FFFFFF; fill = 0x80181820; }
        Draw.glass(ctx, x, y, it.w, it.h, Anim.scaleAlpha(border, p), Anim.scaleAlpha(fill, p));

        if (!it.primary && it.enabled) {
            int strip = it.danger ? 0xFFE5484D : accent;
            ctx.fill(x + 4, y + it.h - 2, x + it.w - 4, y + it.h - 1, Anim.scaleAlpha(strip, (0.25f + 0.75f * hv) * p));
        }

        int tc = !it.enabled ? 0xFF777788 : it.primary ? 0xFFFFFFFF
                : it.danger ? Anim.mix(0xFFFF9A9A, 0xFFFFFFFF, hv) : Anim.mix(0xFFD0D0E0, 0xFFFFFFFF, hv);
        ctx.drawCenteredTextWithShadow(textRenderer, it.label, x + it.w / 2, y + (it.h - 8) / 2, Anim.fadeText(tc, p));
    }

    private void drawChip(DrawContext ctx, Chip c, int mx, int my, float t, int rgb, int accent) {
        float p = Anim.easeOut((t - 0.15f) / 0.4f);
        boolean hover = mx >= c.x && mx < c.x + c.w && my >= c.y && my < c.y + c.h;
        float hv = c.hov.to(hover ? 1f : 0f, 14f);
        float k = c.on.to(c.get.getAsBoolean() ? 1f : 0f, 14f);
        int x = c.x + (int) ((1 - p) * 24);

        Draw.glass(ctx, x, c.y, c.w, c.h, Anim.scaleAlpha(Anim.mix(0x28FFFFFF, Anim.alpha(rgb, 0x90), hv), p),
                Anim.scaleAlpha(Anim.mix(0xB0181826, Anim.alpha(rgb, 0xA0), k * 0.55f), p));
        int dot = Anim.mix(0xFF4A4A5C, accent, k);
        ctx.fill(x + 6, c.y + c.h / 2 - 2, x + 10, c.y + c.h / 2 + 2, Anim.scaleAlpha(dot, p));
        int tw = textRenderer.getWidth(c.label);
        ctx.drawText(textRenderer, c.label, x + 14 + (c.w - 14 - tw) / 2, c.y + (c.h - 8) / 2, Anim.fadeText(0xFFE0E0F0, p), false);
    }

    // ---------- input

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            for (Chip c : chips) {
                if (mx >= c.x && mx < c.x + c.w && my >= c.y && my < c.y + c.h) {
                    Draw.click();
                    c.toggle.run();
                    JOConfig.get().save();
                    return true;
                }
            }
            for (List<Item> row : rows) {
                for (Item it : row) {
                    if (it.enabled && mx >= it.x && mx < it.x + it.w && my >= it.y && my < it.y + it.h) {
                        Draw.click();
                        it.action.run();
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() {
        return true;
    }
}
