package com.gezegen.model.body;

public class KizakliBody extends Body {

    @Override
    public String getTypeName() {
        return "KIZAKLI";
    }

    @Override
    public String getAbilityDescription() {
        return "kayabilir";
    }

    @Override
    public boolean canSlide() {
        return true;
    }
}
