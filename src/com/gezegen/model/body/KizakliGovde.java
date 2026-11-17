package com.gezegen.model.body;

public class KizakliGovde extends Govde {

    @Override
    public String turAdiniAl() {
        return "KIZAKLI";
    }

    @Override
    public String yetenekAciklamasiniAl() {
        return "kayabilir";
    }

    @Override
    public boolean kayabilirMi() {
        return true;
    }
}
