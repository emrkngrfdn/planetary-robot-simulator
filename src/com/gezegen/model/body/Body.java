package com.gezegen.model.body;

/**
 * Tüm robot gövde türlerinin türediği soyut üst sınıf.
 * Zemin kuralları gövde sınıf adına değil bu sınıfın sunduğu yetenek metotlarına bakar.
 */
public abstract class Body {

    public abstract String getTypeName();

    public abstract String getAbilityDescription();

    public boolean canFly() {
        return false;
    }

    public boolean canJump() {
        return false;
    }

    public boolean canSlide() {
        return false;
    }

    public boolean canSwim() {
        return false;
    }
}
