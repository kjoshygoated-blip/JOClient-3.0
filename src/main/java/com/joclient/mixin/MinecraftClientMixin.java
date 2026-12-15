package com.joclient.mixin;

import com.joclient.JOPauseScreen;
import com.joclient.JOTitleScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    /** Title screen and Esc menu are always JOClient's. */
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true, require = 0)
    private Screen jo$swapScreens(Screen screen) {
        if (screen == null) return null;
        if (screen.getClass() == TitleScreen.class) return new JOTitleScreen();
        if (screen.getClass() == GameMenuScreen.class) return new JOPauseScreen();
        return screen;
    }
}
