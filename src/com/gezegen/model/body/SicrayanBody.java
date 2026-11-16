package com.gezegen.model.body;

public class SicrayanBody extends Body {

    @Override
    public String getTypeName() {
        return "SICRAYAN";
    }

    @Override
    public String getAbilityDescription() {
        return "atlayabilir";
    }

    @Override
    public boolean canJump() {
        return true;
    }
}
