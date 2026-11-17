package com.gezegen.model.body;

public class SicrayanGovde extends Govde {

    @Override
    public String turAdiniAl() {
        return "SICRAYAN";
    }

    @Override
    public String yetenekAciklamasiniAl() {
        return "atlayabilir";
    }

    @Override
    public boolean atlayabilirMi() {
        return true;
    }
}
