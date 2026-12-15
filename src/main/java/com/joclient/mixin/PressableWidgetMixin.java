package com.joclient.mixin;

import com.joclient.Anim;
import com.joclient.Draw;
import com.joclient.JOConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin {
    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$button(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ClickableWidget w = (ClickableWidget) (Object) this;
        int x = w.getX(), y = w.getY(), bw = w.getWidth(), bh = w.getHeight();
        boolean active = w.active;
        float h = Anim.of(w).to(w.isHovered() && active ? 1f : 0f, 14f);
        int rgb = JOConfig.get().accent;
        int accent = Draw.argb(rgb);

        int base = !active ? 0x90202028 : 0xC0181822;
        int hot = 0xE0000000 | (Anim.mix(0xFF1E1E2C, accent, 0.28f) & 0xFFFFFF);
        Draw.rrect(ctx, x, y, bw, bh, Anim.mix(base, hot, h));

        int uw = (int) ((bw - 6) * h);
        if (uw > 1) ctx.fill(x + bw / 2 - uw / 2, y + bh - 2, x + bw / 2 + uw / 2, y + bh - 1, accent);

        int tc = !active ? 0xFF777788 : Anim.mix(0xFFDDDDE8, 0xFFFFFFFF, h);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, w.getMessage(),
                x + bw / 2, y + (bh - 8) / 2 - (int) (h), tc);
        ci.cancel();
    }
}
