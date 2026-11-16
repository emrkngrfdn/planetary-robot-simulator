package com.gezegen.model.body;

/**
 * Özel gövde: Yüzen gövde. Metan gölünde 1 enerji harcayarak yüzebilir.
 */
public class YuzenBody extends Body {

    @Override
    public String getTypeName() {
        return "YUZEN";
    }

    @Override
    public String getAbilityDescription() {
        return "yüzebilir";
    }

    @Override
    public boolean canSwim() {
        return true;
    }
}
