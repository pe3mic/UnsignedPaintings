package com.pe3mic.UnsignedPaintings.gui;

import com.pe3mic.UnsignedPaintings.access.AbstractSignEditScreenAccessor;
import com.pe3mic.UnsignedPaintings.access.SignBlockEntityAccessor;
import com.pe3mic.UnsignedPaintings.rendering.SignSideInfo;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.world.level.block.entity.SignBlockEntity;

public class SignEditingInfo {
    public final SignBlockEntity sign;

    public final AbstractSignEditScreenAccessor screen;

    public TextFieldHelper selectionManager;

    public SignEditingInfo(SignBlockEntity sign, AbstractSignEditScreenAccessor screen) {
        this.sign = sign;
        this.screen = screen;
    }

    public void setSelectionManager(TextFieldHelper selectionManager) {
        this.selectionManager = selectionManager;
    }

    public SignSideInfo getSideInfo(boolean front) {
        return ((SignBlockEntityAccessor)sign).unsignedPaintings$getSideInfo(front);
    }
}
