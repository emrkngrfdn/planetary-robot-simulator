package com.gezegen.model.body;

public class HavaliGovde extends Govde {

    @Override
    public String turAdiniAl() {
        return "HAVALI";
    }

    @Override
    public String yetenekAciklamasiniAl() {
        return "uçabilir";
    }

    @Override
    public boolean ucabilirMi() {
        return true;
    }
}
