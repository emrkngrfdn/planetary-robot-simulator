package com.gezegen.model;

/**
 * Robotun harita üzerindeki yönünü ve birim adım vektörünü temsil eder.
 */
public enum Yon {
    E(1, 0),
    S(0, 1),
    W(-1, 0),
    N(0, -1);

    private final int yatayDegisim;
    private final int dikeyDegisim;

    Yon(int yatayDegisim, int dikeyDegisim) {
        this.yatayDegisim = yatayDegisim;
        this.dikeyDegisim = dikeyDegisim;
    }

    public int yatayDegisimiAl() {
        return yatayDegisim;
    }

    public int dikeyDegisimiAl() {
        return dikeyDegisim;
    }

    public Yon sagaDon() {
        return switch (this) {
            case E -> S;
            case S -> W;
            case W -> N;
            case N -> E;
        };
    }

    public Yon solaDon() {
        return switch (this) {
            case E -> N;
            case N -> W;
            case W -> S;
            case S -> E;
        };
    }
}
