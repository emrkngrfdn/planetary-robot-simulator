package com.gezegen.model.body;

public class HavaliBody extends Body {

    @Override
    public String getTypeName() {
        return "HAVALI";
    }

    @Override
    public String getAbilityDescription() {
        return "uçabilir";
    }

    @Override
    public boolean canFly() {
        return true;
    }
}
