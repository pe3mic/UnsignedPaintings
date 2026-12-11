package com.pe3mic.UnsignedPaintings.rendering;

import java.util.ArrayList;
import java.util.List;

public record ShapedBack(int width, int height, List<Rect> rects, List<Edge> edges) {
    public record Rect(int x0, int y0, int x1, int y1) {}

    public enum Side { POS_X, NEG_X, POS_Y, NEG_Y }

    public record Edge(Side side, int line, int start, int end) {}

    public static ShapedBack fromMask(boolean[] mask, int width, int height) {
        boolean transparent = false;
        for (boolean opaque : mask) {
            if (!opaque) {
                transparent = true;
                break;
            }
        }
        if (!transparent) return null;

        return new ShapedBack(width, height, buildRects(mask, width, height), buildEdges(mask, width, height));
    }

    private static List<Rect> buildRects(boolean[] mask, int width, int height) {
        List<Rect> rects = new ArrayList<>();
        boolean[] used = new boolean[mask.length];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (!mask[y * width + x] || used[y * width + x]) continue;

                int x1 = x;
                while (x1 < width && mask[y * width + x1] && !used[y * width + x1]) x1++;

                int y1 = y + 1;
                while (y1 < height && rowFilled(mask, used, width, y1, x, x1)) y1++;

                for (int fy = y; fy < y1; fy++) {
                    for (int fx = x; fx < x1; fx++) used[fy * width + fx] = true;
                }
                rects.add(new Rect(x, y, x1, y1));
            }
        }
        return rects;
    }

    private static boolean rowFilled(boolean[] mask, boolean[] used, int width, int y, int x0, int x1) {
        for (int x = x0; x < x1; x++) {
            if (!mask[y * width + x] || used[y * width + x]) return false;
        }
        return true;
    }

    private static List<Edge> buildEdges(boolean[] mask, int width, int height) {
        List<Edge> edges = new ArrayList<>();
        for (int y = 0; y <= height; y++) {
            final int line = y;
            addRuns(edges, Side.POS_Y, line, width, x -> opaque(mask, width, height, x, line) && !opaque(mask, width, height, x, line - 1));
            addRuns(edges, Side.NEG_Y, line, width, x -> opaque(mask, width, height, x, line - 1) && !opaque(mask, width, height, x, line));
        }
        for (int x = 0; x <= width; x++) {
            final int line = x;
            addRuns(edges, Side.NEG_X, line, height, y -> opaque(mask, width, height, line, y) && !opaque(mask, width, height, line - 1, y));
            addRuns(edges, Side.POS_X, line, height, y -> opaque(mask, width, height, line - 1, y) && !opaque(mask, width, height, line, y));
        }
        return edges;
    }

    private interface CellTest {
        boolean test(int i);
    }

    private static void addRuns(List<Edge> edges, Side side, int line, int length, CellTest test) {
        int start = -1;
        for (int i = 0; i <= length; i++) {
            boolean hit = i < length && test.test(i);
            if (hit && start < 0) start = i;
            if (!hit && start >= 0) {
                edges.add(new Edge(side, line, start, i));
                start = -1;
            }
        }
    }

    private static boolean opaque(boolean[] mask, int width, int height, int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height && mask[y * width + x];
    }
}
