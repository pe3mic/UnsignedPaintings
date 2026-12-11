package com.pe3mic.UnsignedPaintings.access;

import com.pe3mic.UnsignedPaintings.rendering.OverlayInfo;

public interface BannerBlockEntityRenderStateAccessor {
    void unsignedPaintings$setOverlayInfo(OverlayInfo info);

    OverlayInfo unsignedPaintings$getOverlayInfo();
}
