package com.joclient.mixin;

import com.joclient.JOTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes every vanilla menu background: panorama (trees), gray dirt tile, in-game blur panel. */
@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Shadow public int width;
    @Shadow public int height;
    @Shadow protected abstract void applyBlur();

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void jo$background(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (MinecraftClient.getInstance().world != null) applyBlur();
        JOTheme.drawBackground(ctx, width, height);
        ci.cancel();
    }

    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$panorama(DrawContext ctx, float delta, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "renderInGameBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$inGame(DrawContext ctx, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "renderDarkening(Lnet/minecraft/client/gui/DrawContext;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$dark(DrawContext ctx, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "renderDarkening(Lnet/minecraft/client/gui/DrawContext;IIII)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$darkArea(DrawContext ctx, int x, int y, int w, int h, CallbackInfo ci) {
        ctx.fill(x, y, x + w, y + h, 0x70000000);
        ci.cancel();
    }
}
