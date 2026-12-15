package com.joclient.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntryListWidget.class)
public abstract class EntryListWidgetMixin {
    @Inject(method = {"drawMenuListBackground", "renderListBackground"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$listBg(DrawContext ctx, CallbackInfo ci) {
        ClickableWidget w = (ClickableWidget) (Object) this;
        ctx.fill(w.getX(), w.getY(), w.getX() + w.getWidth(), w.getY() + w.getHeight(), 0x700B0B14);
        ci.cancel();
    }

    @Inject(method = {"drawHeaderAndFooterSeparators", "renderListSeparators"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void jo$listSep(DrawContext ctx, CallbackInfo ci) {
        ci.cancel();
    }
}
