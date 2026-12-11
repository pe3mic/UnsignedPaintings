package com.pe3mic.UnsignedPaintings.access;

import com.pe3mic.UnsignedPaintings.rendering.PaintingInfo;

public interface SignBlockEntityRenderStateAccessor {
    void unsignedPaintings$setFrontInfo(PaintingInfo info);
    void unsignedPaintings$setBackInfo(PaintingInfo info);
    void unsignedPaintings$setRotation(float rotation);

    PaintingInfo unsignedPaintings$getFrontInfo();
    PaintingInfo unsignedPaintings$getBackInfo();
    float unsignedPaintings$getRotation();
}
