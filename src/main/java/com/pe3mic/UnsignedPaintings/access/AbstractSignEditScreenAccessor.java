package com.pe3mic.UnsignedPaintings.access;

import com.pe3mic.UnsignedPaintings.rendering.SignSideInfo;

public interface AbstractSignEditScreenAccessor {
    int unsignedPaintings$paste(String s, int selectionStart, int selectionEnd, boolean setText);

    void unsignedPaintings$clear(boolean setText);

    void unsignedPaintings$setVisibility(boolean to);

    void unsignedPaintings$initSliders(SignSideInfo info);

    String unsignedPaintings$getText();

    int unsignedPaintings$internalRenderState();
}
