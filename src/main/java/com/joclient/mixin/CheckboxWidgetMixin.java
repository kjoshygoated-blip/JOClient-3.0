package com.joclient.mixin;

import com.joclient.Anim;
import com.joclient.Draw;
import com.joclient.JOConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CheckboxWidget.class)
public abstract class CheckboxWidgetMixin {
    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$checkbox(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ClickableWidget w = (ClickableWidget) (Object) this;
        boolean checked = ((CheckboxWidget) (Object) this).isChecked();
        int x = w.getX(), y = w.getY(), bh = w.getHeight();
        int accent = Draw.argb(JOConfig.get().accent);
        float k = Anim.of(w).to(checked ? 1f : 0f, 16f);

        int bs = 14, by = y + (bh - bs) / 2;
        Draw.rrect(ctx, x, by, bs, bs, Anim.mix(w.isHovered() ? 0xFF34344A : 0xFF2A2A38, accent, k));
        int dot = (int) (6 * k);
        if (dot > 0) Draw.rrect(ctx, x + 7 - dot / 2, by + 7 - dot / 2, dot, dot, 0xFFFFFFFF);

        ctx.drawText(MinecraftClient.getInstance().textRenderer, w.getMessage(), x + bs + 6, y + (bh - 8) / 2, 0xFFFFFFFF, true);
        ci.cancel();
    }
}
