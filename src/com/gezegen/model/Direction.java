package com.gezegen.model;

/**
 * Robotun harita üzerindeki yönünü ve birim adım vektörünü temsil eder.
 */
public enum Direction {
    E(1, 0),
    S(0, 1),
    W(-1, 0),
    N(0, -1);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public Direction turnRight() {
        return switch (this) {
            case E -> S;
            case S -> W;
            case W -> N;
            case N -> E;
        };
    }

    public Direction turnLeft() {
        return switch (this) {
            case E -> N;
            case N -> W;
            case W -> S;
            case S -> E;
        };
    }
}
