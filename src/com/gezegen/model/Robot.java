package com.gezegen.model;

import com.gezegen.model.body.Body;

/**
 * Haritada paket taşıyan kargo robotunu temsil eder.
 * Konum, yön, enerji ve durum yalnızca kendi metotlarıyla değiştirilir (kapsülleme).
 */
public class Robot {

    private final int id;
    private final Body body;
    private int x;
    private int y;
    private Direction direction;
    private int energy;
    private RobotStatus status;

    public Robot(int id, Body body, int startX, int startY, int initialEnergy) {
        this.id = id;
        this.body = body;
        this.x = startX;
        this.y = startY;
        this.direction = Direction.E;
        this.energy = initialEnergy;
        this.status = RobotStatus.AKTIF;
    }

    public int getId() {
        return id;
    }

    public Body getBody() {
        return body;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getEnergy() {
        return energy;
    }

    public RobotStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == RobotStatus.AKTIF;
    }

    public boolean isOnMap() {
        return status != RobotStatus.TESLIM;
    }

    public void moveTo(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }

    public void turnRight() {
        if (isActive()) {
            this.direction = this.direction.turnRight();
        }
    }

    public void turnLeft() {
        if (isActive()) {
            this.direction = this.direction.turnLeft();
        }
    }

    public boolean canAfford(int cost) {
        return this.energy >= cost;
    }

    public void consumeEnergy(int cost) {
        if (cost < 0 || cost > this.energy) {
            throw new IllegalStateException("Yetersiz veya geçersiz enerji harcaması.");
        }
        this.energy -= cost;
    }

    public void markDelivered() {
        this.status = RobotStatus.TESLIM;
    }

    public void markOutOfEnergy() {
        this.status = RobotStatus.ENERJISIZ;
    }

    public String formatOutputLine() {
        return String.format(
                "ROBOT %d %s KONUM %d %d YON %s ENERJI %d DURUM %s",
                id,
                body.getTypeName(),
                x,
                y,
                direction.name(),
                energy,
                status.name()
        );
    }
}
