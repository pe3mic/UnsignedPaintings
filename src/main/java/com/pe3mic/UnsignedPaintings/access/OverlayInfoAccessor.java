package com.pe3mic.UnsignedPaintings.access;

import com.pe3mic.UnsignedPaintings.rendering.OverlayInfo;

public interface OverlayInfoAccessor {
    OverlayInfo unsignedPaintings$getOverlayInfo();

    void unsignedPaintings$reloadIfNeeded();
}
