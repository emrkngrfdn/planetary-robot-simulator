package com.gezegen.model.body;

/**
 * Özel gövde: Yüzen gövde. Metan gölünde 1 enerji harcayarak yüzebilir.
 */
public class YuzenGovde extends Govde {

    @Override
    public String turAdiniAl() {
        return "YUZEN";
    }

    @Override
    public String yetenekAciklamasiniAl() {
        return "yüzebilir";
    }

    @Override
    public boolean yuzebilirMi() {
        return true;
    }
}
