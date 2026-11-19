package com.gezegen.model.body;

/**
 * Özel gövde: Amfibi gövde. Hem kraterli kayalardan atlayabilir hem de metan gölü/çamurda yüzebilir.
 */
public class AmfibiGovde extends Govde {

    @Override
    public String turAdiniAl() {
        return "AMFIBI";
    }

    @Override
    public String yetenekAciklamasiniAl() {
        return "atlayabilir, yüzebilir";
    }

    @Override
    public boolean atlayabilirMi() {
        return true;
    }

    @Override
    public boolean yuzebilirMi() {
        return true;
    }
}
