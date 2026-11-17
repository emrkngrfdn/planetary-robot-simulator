package com.gezegen.model.body;

/**
 * Tüm robot gövde türlerinin türediği soyut üst sınıf.
 * Zemin kuralları gövde sınıf adına değil bu sınıfın sunduğu yetenek metotlarına bakar.
 */
public abstract class Govde {

    public abstract String turAdiniAl();

    public abstract String yetenekAciklamasiniAl();

    public boolean ucabilirMi() {
        return false;
    }

    public boolean atlayabilirMi() {
        return false;
    }

    public boolean kayabilirMi() {
        return false;
    }

    public boolean yuzebilirMi() {
        return false;
    }

    /**
     * Özel gövdeler için belirli bir zemin sembolünde özel enerji maliyeti döndürür.
     * Negatif değer geçemez anlamına gelir; null ise standart zemin kuralı uygulanır.
     */
    public Integer ozelZeminMaliyetiAl(char zeminSembolu) {
        return null;
    }
}
