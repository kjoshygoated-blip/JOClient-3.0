package com.joclient.mixin;

import com.joclient.JOBars;
import com.joclient.JOConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.world.GameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "renderStatusBars", at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$status(DrawContext ctx, CallbackInfo ci) {
        if (!JOConfig.get().customBars) return;
        JOBars.drawStatus(ctx);
        ci.cancel();
    }

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$hotbar(DrawContext ctx, RenderTickCounter tick, CallbackInfo ci) {
        if (!JOConfig.get().customBars) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.interactionManager != null && mc.interactionManager.getCurrentGameMode() == GameMode.SPECTATOR) return;
        JOBars.drawHotbar(ctx);
        ci.cancel();
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$xpBar(DrawContext ctx, int x, CallbackInfo ci) {
        if (JOConfig.get().customBars) ci.cancel();
    }

    @Inject(method = "renderExperienceLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$xpLevel(DrawContext ctx, RenderTickCounter tick, CallbackInfo ci) {
        if (JOConfig.get().customBars) ci.cancel();
    }
}
