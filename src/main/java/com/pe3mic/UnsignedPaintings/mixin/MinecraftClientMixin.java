package com.pe3mic.UnsignedPaintings.mixin;

import com.pe3mic.UnsignedPaintings.UnsignedPaintingsClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftClientMixin {
    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At("RETURN"))
    private void disconnect(CallbackInfo ci) {
        UnsignedPaintingsClient.imageManager.save();
        UnsignedPaintingsClient.imageManager.autoBlockNew = false;
        UnsignedPaintingsClient.imageManager.reloadAll();
    }
}