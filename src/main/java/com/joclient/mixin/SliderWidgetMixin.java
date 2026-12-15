package com.joclient.mixin;

import com.joclient.Anim;
import com.joclient.Draw;
import com.joclient.JOConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SliderWidget.class)
public abstract class SliderWidgetMixin {
    @Shadow protected double value;

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$slider(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ClickableWidget w = (ClickableWidget) (Object) this;
        int x = w.getX(), y = w.getY(), bw = w.getWidth(), bh = w.getHeight();
        float h = Anim.of(w).to(w.isHovered() ? 1f : 0f, 14f);
        int accent = Draw.argb(JOConfig.get().accent);

        Draw.rrect(ctx, x, y, bw, bh, Anim.mix(0xC0181822, 0xE0242438, h));
        int fill = (int) ((bw - 4) * Math.max(0, Math.min(1, value)));
        if (fill > 1) Draw.rrect(ctx, x + 2, y + 2, Math.max(4, fill), bh - 4, Anim.alpha(JOConfig.get().accent, 0x70 + (int) (0x30 * h)));
        Draw.rrect(ctx, x + 2 + Math.max(0, fill - 3), y + 1, 4, bh - 2, accent);

        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, w.getMessage(),
                x + bw / 2, y + (bh - 8) / 2, 0xFFFFFFFF);
        ci.cancel();
    }
}
