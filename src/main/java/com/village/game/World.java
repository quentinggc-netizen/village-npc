package com.village.game;

public class World {
    public static final char TREE = '#';
    public static final char WATER = '~';
    public static final char GRASS = '.';
    public static final char PATH = ',';
    public static final char HOUSE = 'H';

    private final char[][] tiles;
    private final int width;
    private final int height;

    public World(String[] rows) {
        this.height = rows.length;
        int w = 0;
        for (String row : rows) {
            w = Math.max(w, row.length());
        }
        this.width = w;
        this.tiles = new char[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[y][x] = x < rows[y].length() ? rows[y].charAt(x) : TREE;
            }
        }
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public char tileAt(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return TREE;
        }
        return tiles[y][x];
    }

    public boolean isWalkable(int x, int y) {
        char t = tileAt(x, y);
        return t == GRASS || t == PATH;
    }
}
