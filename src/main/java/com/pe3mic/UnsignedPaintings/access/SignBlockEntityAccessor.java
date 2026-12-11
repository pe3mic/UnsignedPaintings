package com.pe3mic.UnsignedPaintings.access;

import com.pe3mic.UnsignedPaintings.rendering.*;

public interface SignBlockEntityAccessor {
    PaintingInfo unsignedPaintings$getFrontPaintingInfo();

    PaintingInfo unsignedPaintings$getBackPaintingInfo();

    SignSideInfo unsignedPaintings$getSideInfo(boolean front);

    boolean unsignedPaintings$hasSignSideInfo(SignSideInfo info);

    void unsignedPaintings$reloadIfNeeded();

    boolean unsignedPaintings$shouldHide();

    void unsignedPaintings$tryRegisterRefreshOnLoadCallback();
}
