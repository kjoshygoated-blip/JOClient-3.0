package com.joclient;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class JOTitleScreen extends Screen {
    private static final String[] NAMES = {"Singleplayer", "Multiplayer", "Options", "JOClient Settings", "Quit Game"};
    private static final String[] DESC = {"Play your worlds", "Join a server", "Game options", "Client and HUD", "Exit the game"};
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    private final long start = System.nanoTime();
    private final Smooth[] hov = new Smooth[NAMES.length];
    private final Smooth indY = new Smooth(0), indA = new Smooth(0);
    private boolean bgDone;
    private int sw, itemsY;
    private static final int TOP = 26, BOT = 18, ITEM_H = 30;

    public JOTitleScreen() {
        super(Text.literal("JOClient"));
        for (int i = 0; i < hov.length; i++) hov[i] = new Smooth(0);
    }

    @Override
    protected void init() {
        sw = Math.min(190, width / 2);
        itemsY = TOP + Math.max(30, (height - TOP - BOT - NAMES.length * ITEM_H) / 2);
        indY.v = itemsY + 4;
    }

    private int hoverIdx(double mx, double my) {
        if (mx < 0 || mx >= sw) return -1;
        for (int i = 0; i < NAMES.length; i++) {
            int yi = itemsY + i * ITEM_H;
            if (my >= yi && my < yi + ITEM_H - 2) return i;
        }
        return -1;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        bgDone = true;
        super.renderBackground(ctx, mx, my, delta);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        if (!bgDone) renderBackground(ctx, mx, my, delta);

        float t = (System.nanoTime() - start) / 1_000_000_000f;
        JOConfig cfg = JOConfig.get();
        int accent = Draw.argb(cfg.accent);
        TextRenderer tr = textRenderer;
        String name = client.getSession().getUsername();

        int mainW = width - sw;
        int cx = sw + mainW / 2;
        int cy = TOP + (height - TOP - BOT) / 2;

        // ---- main area: floating logo, shimmer bar, tagline, welcome card
        int full = tr.getWidth("JOClient");
        float s = Math.max(2f, Math.min(5f, (mainW - 40f) / full));
        int logoH = (int) (8 * s);
        int topY = cy - (logoH + 88) / 2;
        float lp = Anim.easeOut((t - 0.15f) / 0.7f);
        float floatY = (float) Math.sin(t * 1.3) * 3f;

        ctx.getMatrices().push();
        ctx.getMatrices().translate(cx, topY + (1 - lp) * 24 + floatY, 0);
        ctx.getMatrices().scale(s, s, 1f);
        ctx.drawText(tr, "JO", -full / 2, 0, Anim.fadeText(accent, lp), true);
        ctx.drawText(tr, "Client", -full / 2 + tr.getWidth("JO"), 0, Anim.fadeText(0xFFFFFFFF, lp), true);
        ctx.getMatrices().pop();

        int barW = (int) (full * s * 0.8f), barX = cx - barW / 2, barY = topY + logoH + 8;
        ctx.fill(barX, barY, barX + barW, barY + 2, Anim.alpha(cfg.accent, (int) (0x50 * lp)));
        float sp = ((t * 0.6f) % 1.5f) - 0.25f;
        int segX = barX + (int) (sp * barW);
        int x1 = Math.max(barX, segX), x2 = Math.min(barX + barW, segX + 44);
        if (x2 > x1) ctx.fill(x1, barY, x2, barY + 2, Anim.scaleAlpha(accent, lp));

        String tag = "Fast. Clean. Yours.";
        int n = (int) Math.min(tag.length(), Math.max(0f, (t - 0.7f) * 14f));
        ctx.drawText(tr, tag.substring(0, n), cx - tr.getWidth(tag) / 2, barY + 10, 0xFF9A9AAE, false);

        float cp = Anim.easeOut((t - 1.0f) / 0.6f);
        int cw = Math.min(230, mainW - 30), ch = 46;
        int cl = cx - cw / 2, ct = barY + 36 + (int) ((1 - cp) * 12);
        if (cp > 0.02f) {
            Draw.rrect(ctx, cl, ct, cw, ch, Anim.scaleAlpha(0xC0141420, cp));
            ctx.fill(cl, ct + 3, cl + 2, ct + ch - 3, Anim.scaleAlpha(accent, cp));
            if (cp > 0.6f) PlayerSkinDrawer.draw(ctx, client.getSkinProvider().getSkinTextures(client.getGameProfile()), cl + 9, ct + 8, 30);
            ctx.drawText(tr, "Welcome back,", cl + 46, ct + 7, Anim.fadeText(0xFF8A8A99, cp), false);
            ctx.drawText(tr, name, cl + 46, ct + 19, Anim.fadeText(accent, cp), true);
            ctx.drawText(tr, "Right Shift opens settings", cl + 46, ct + 32, Anim.fadeText(0xFF6A6A7A, cp), false);
        }

        // ---- sidebar
        ctx.fill(0, TOP, sw, height - BOT, 0xB00C0C14);
        ctx.fill(sw - 1, TOP, sw, height - BOT, Anim.alpha(cfg.accent, 0x50));
        ctx.drawText(tr, "MENU", 16, TOP + 12, Anim.fadeText(0xFF5A5A6E, Anim.easeOut(t / 0.4f)), false);

        int hi = hoverIdx(mx, my);
        float iy = indY.to(hi >= 0 ? itemsY + hi * ITEM_H + 4 : indY.v, 16f);
        float ia = indA.to(hi >= 0 ? 1f : 0f, 12f);
        ctx.fill(8, (int) iy, 11, (int) iy + ITEM_H - 12 + 2, Anim.scaleAlpha(accent, ia));

        for (int i = 0; i < NAMES.length; i++) {
            int yi = itemsY + i * ITEM_H;
            float p = Anim.easeOut((t - (0.1f + 0.07f * i)) / 0.45f);
            int xo = (int) (-(1 - p) * sw * 0.6f);
            float hv = hov[i].to(hi == i ? 1f : 0f, 14f);
            boolean quit = i == NAMES.length - 1;

            if (hv > 0.02f) Draw.rrect(ctx, 14 + xo, yi, sw - 24, ITEM_H - 4, Anim.alpha(cfg.accent, (int) (0x38 * hv)));
            int lc = quit ? Anim.mix(0xFFE88888, 0xFFFF6B6B, hv) : Anim.mix(0xFFB8B8C8, 0xFFFFFFFF, hv);
            int tx = 22 + xo + (int) (4 * hv);
            ctx.drawText(tr, NAMES[i], tx, yi + 5, Anim.fadeText(lc, p), true);
            ctx.drawText(tr, DESC[i], tx, yi + 16, Anim.fadeText(0xFF6A6A7A, p), false);
        }

        // ---- top bar
        float tp = Anim.easeOut(t / 0.4f);
        int tOff = (int) (-(1 - tp) * TOP);
        ctx.fill(0, tOff, width, TOP + tOff, 0xD00A0A12);
        ctx.fill(0, TOP - 1 + tOff, width, TOP + tOff, Anim.alpha(cfg.accent, 0x60));
        ctx.drawText(tr, "JO", 10, 9 + tOff, accent, true);
        ctx.drawText(tr, "Client", 10 + tr.getWidth("JO"), 9 + tOff, 0xFFFFFFFF, true);
        String right = name + "   " + LocalTime.now().format(CLOCK);
        int rw = tr.getWidth(right);
        ctx.fill(width - 10 - rw - 10, 12 + tOff, width - 10 - rw - 6, 16 + tOff, accent);
        ctx.drawText(tr, right, width - 10 - rw, 9 + tOff, 0xFFC8C8D8, false);

        // ---- bottom bar
        int bOff = (int) ((1 - tp) * BOT);
        ctx.fill(0, height - BOT + bOff, width, height + bOff, 0xD00A0A12);
        ctx.fill(0, height - BOT + bOff, width, height - BOT + 1 + bOff, Anim.alpha(cfg.accent, 0x40));
        String ver = FabricLoader.getInstance().getModContainer("joclient")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("dev");
        ctx.drawText(tr, "JOClient v" + ver + "  |  Minecraft 1.21.4  |  Fabric", 10, height - BOT + 6 + bOff, 0xFF6A6A7A, false);
        String fps = client.getCurrentFps() + " FPS";
        ctx.drawText(tr, fps, width - 10 - tr.getWidth(fps), height - BOT + 6 + bOff, 0xFF6A6A7A, false);
        bgDone = false;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            int i = hoverIdx(mx, my);
            if (i >= 0) {
                client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                switch (i) {
                    case 0 -> client.setScreen(new SelectWorldScreen(this));
                    case 1 -> client.setScreen(new MultiplayerScreen(this));
                    case 2 -> client.setScreen(new OptionsScreen(this, client.options));
                    case 3 -> client.setScreen(new SettingsScreen(this));
                    default -> client.scheduleStop();
                }
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
