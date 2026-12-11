package com.pe3mic.UnsignedPaintings.mixin;

import com.pe3mic.UnsignedPaintings.access.SignBlockEntityRenderStateAccessor;
import com.pe3mic.UnsignedPaintings.rendering.PaintingInfo;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(SignRenderState.class)
public class SignBlockEntityRenderStateMixin implements SignBlockEntityRenderStateAccessor {
    @Unique
    PaintingInfo frontInfo;

    @Unique
    PaintingInfo backInfo;

    @Unique
    float rotation;

    @Override
    public void unsignedPaintings$setFrontInfo(PaintingInfo info) {
        frontInfo = info;
    }

    @Override
    public void unsignedPaintings$setBackInfo(PaintingInfo info) {
        backInfo = info;
    }

    @Override
    public void unsignedPaintings$setRotation(float rotation) {
        this.rotation = rotation;
    }

    @Override
    public PaintingInfo unsignedPaintings$getFrontInfo() {
        return frontInfo;
    }

    @Override
    public PaintingInfo unsignedPaintings$getBackInfo() {
        return backInfo;
    }

    @Override
    public float unsignedPaintings$getRotation() {
        return rotation;
    }
}
