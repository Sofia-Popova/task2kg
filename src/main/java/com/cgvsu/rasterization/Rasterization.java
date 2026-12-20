package com.cgvsu.rasterization;

public class Rasterization {

    public static void drawLineBresenham(PixelDrawer pd, int x1, int y1, int x2, int y2, int color) {
        boolean isHorizontal = Math.abs(x2 - x1) > Math.abs(y2 - y1);

        int dx = isHorizontal ? x2 - x1 : y2 - y1;
        int dy = isHorizontal ? y2 - y1 : x2 - x1;

        int x = isHorizontal ? x1 : y1;
        int y = isHorizontal ? y1 : x1;
        int stepX = dx >= 0 ? 1 : -1;
        int stepY = dy >= 0 ? 1 : -1;
        dx = Math.abs(dx);
        dy = Math.abs(dy);
        int d = dx - 2 * dy;

        for (int i = 0; i <= dx; i++) {
            pd.putPixel((isHorizontal ? x : y), (isHorizontal ? y : x), color);
            x += stepX;
            if (d < 0) {
                y += stepY;
                d += 2 * dx;
            }
            d -= 2 * dy;
        }
    }
}
