package com.gezegen.simulation;

import com.gezegen.model.terrain.Terrain;

/**
 * Gezegen haritasının boyutlarını ve zemin ızgarasını tutar.
 */
public class GridMap {

    private final int width;
    private final int height;
    private final Terrain[][] grid;

    public GridMap(int width, int height, Terrain[][] grid) {
        this.width = width;
        this.height = height;
        this.grid = grid;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isInBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public Terrain getTerrain(int x, int y) {
        return grid[y][x];
    }
}
