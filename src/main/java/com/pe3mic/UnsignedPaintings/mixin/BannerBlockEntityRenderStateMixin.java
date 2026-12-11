package com.pe3mic.UnsignedPaintings.mixin;

import com.pe3mic.UnsignedPaintings.access.BannerBlockEntityRenderStateAccessor;
import com.pe3mic.UnsignedPaintings.rendering.OverlayInfo;
import net.minecraft.client.renderer.blockentity.state.BannerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BannerRenderState.class)
public class BannerBlockEntityRenderStateMixin implements BannerBlockEntityRenderStateAccessor {
    @Unique
    private OverlayInfo overlayInfo;

    @Override
    public void unsignedPaintings$setOverlayInfo(OverlayInfo info) {
        this.overlayInfo = info;
    }

    @Override
    public OverlayInfo unsignedPaintings$getOverlayInfo() {
        return overlayInfo;
    }
}
