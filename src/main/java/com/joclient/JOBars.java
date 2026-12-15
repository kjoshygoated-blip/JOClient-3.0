package com.joclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

/** JOClient health / hunger / armor / xp bars and hotbar. */
public final class JOBars {
    private static final Smooth HP = new Smooth(1), TRAIL = new Smooth(1), FOOD = new Smooth(1), SEL = new Smooth(-1);

    private static float clamp(float v) { return Math.max(0f, Math.min(1f, v)); }

    public static void drawStatus(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        TextRenderer tr = mc.textRenderer;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int x0 = w / 2 - 98, y = h - 42;
        int accent = Draw.argb(JOConfig.get().accent);
        double t = (System.currentTimeMillis() % 100000L) / 1000.0;

        if (mc.interactionManager.hasStatusBars()) {
            float hpT = clamp(p.getHealth() / Math.max(1f, p.getMaxHealth()));
            if (hpT > TRAIL.v) TRAIL.v = hpT;               // trail only lags when losing health
            float hp = HP.to(hpT, 18f);
            float trail = TRAIL.to(hpT, 3.5f);
            int red = 0xFFE5484D;
            if (hpT < 0.3f) red = Anim.mix(0xFFB02A30, 0xFFFF6B70, 0.5f + 0.5f * (float) Math.sin(t * 8));
            bar(ctx, tr, x0, y, 88, 10, hp, trail, red, 0xFFFFFFFF, String.valueOf((int) Math.ceil(p.getHealth())));

            float absF = clamp(p.getAbsorptionAmount() / Math.max(1f, p.getMaxHealth()));
            if (absF > 0) ctx.fill(x0 + 1, y + 8, x0 + 1 + (int) (86 * absF), y + 9, 0xFFFFC83D);

            float foodT = clamp(p.getHungerManager().getFoodLevel() / 20f);
            float food = FOOD.to(foodT, 14f);
            bar(ctx, tr, x0 + 108, y, 88, 10, food, food, 0xFFF5A623, 0x00000000, String.valueOf(p.getHungerManager().getFoodLevel()));

            int armor = p.getArmor();
            if (armor > 0) thin(ctx, x0, y - 5, 88, clamp(armor / 20f), 0xFF9AA5B1);
            if (p.getAir() < p.getMaxAir()) thin(ctx, x0 + 108, y - 5, 88, clamp(p.getAir() / (float) p.getMaxAir()), 0xFF4CC9F0);
        }

        if (mc.interactionManager.hasExperienceBar()) {
            if (p.experienceLevel > 0) {
                ctx.drawCenteredTextWithShadow(tr, String.valueOf(p.experienceLevel), w / 2, y + 1, 0xFF7CFF6B);
            }
            ctx.fill(x0, h - 6, x0 + 196, h - 3, 0xB0101018);
            int fw = (int) (194 * clamp(p.experienceProgress));
            if (fw > 0) ctx.fill(x0 + 1, h - 5, x0 + 1 + fw, h - 4, 0xFF7CFF6B);
        }
    }

    private static void bar(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, float frac, float trail,
                            int color, int trailColor, String label) {
        Draw.rrect(ctx, x, y, w, h, 0xB0101018);
        int iw = w - 2;
        int tw = (int) (iw * trail), fw = (int) (iw * frac);
        if ((trailColor >>> 24) != 0 && tw > fw) ctx.fill(x + 1 + fw, y + 1, x + 1 + tw, y + h - 1, Anim.alpha(trailColor, 0x90));
        if (fw > 0) {
            ctx.fill(x + 1, y + 1, x + 1 + fw, y + h - 1, color);
            ctx.fill(x + 1, y + 1, x + 1 + fw, y + 2, 0x35FFFFFF);
        }
        ctx.drawText(tr, label, x + w - 4 - tr.getWidth(label), y + 1, 0xFFFFFFFF, true);
    }

    private static void thin(DrawContext ctx, int x, int y, int w, float frac, int color) {
        ctx.fill(x, y, x + w, y + 3, 0xB0101018);
        int fw = (int) ((w - 2) * frac);
        if (fw > 0) ctx.fill(x + 1, y + 1, x + 1 + fw, y + 2, color);
    }

    public static void drawHotbar(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerEntity p = mc.player;
        if (p == null) return;
        TextRenderer tr = mc.textRenderer;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int x0 = w / 2 - 98, y = h - 28;
        int rgb = JOConfig.get().accent;
        int accent = Draw.argb(rgb);
        PlayerInventory inv = p.getInventory();
        int sel = inv.selectedSlot;

        float target = x0 + sel * 22;
        if (SEL.v < 0) SEL.v = target;
        int sx = Math.round(SEL.to(target, 20f));

        for (int i = 0; i < 9; i++) Draw.rrect(ctx, x0 + i * 22, y, 20, 20, 0xB0101018);
        Draw.rrect(ctx, sx, y, 20, 20, Anim.alpha(rgb, 0x80));
        ctx.fill(sx + 3, y + 18, sx + 17, y + 20, accent);

        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            ctx.drawItem(st, x0 + i * 22 + 2, y + 2);
            ctx.drawStackOverlay(tr, st, x0 + i * 22 + 2, y + 2);
        }

        ItemStack off = p.getOffHandStack();
        if (!off.isEmpty()) {
            int ox = x0 - 26;
            Draw.rrect(ctx, ox, y, 20, 20, 0xB0101018);
            ctx.drawItem(off, ox + 2, y + 2);
            ctx.drawStackOverlay(tr, off, ox + 2, y + 2);
        }
    }
}
