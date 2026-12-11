package com.pe3mic.UnsignedPaintings.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.pe3mic.UnsignedPaintings.UnsignedPaintingsClient;
import com.pe3mic.UnsignedPaintings.commands.UnsignedPaintingsCommands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.util.function.Consumer;
import net.minecraft.client.Screenshot;

@Mixin(Screenshot.class)
public class ScreenshotRecorderMixin {
    //@Inject(at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;writeToFile(Ljava/io/File;)V"), method = "method_22691")
    //private static void onScreenshot(NativeImage nativeImage, File file, Consumer<?> consumer, CallbackInfo ci) {
    //    String filename = file.getPath().replace(UnsignedPaintingsClient.getScreenshotDirectory(), "");
    //    UnsignedPaintingsCommands.recentScreenshots.add(filename);
    //}
}
