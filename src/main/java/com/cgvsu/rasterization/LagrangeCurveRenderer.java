package com.cgvsu.rasterization;

import com.cgvsu.interpolation.LagrangeInterpolation;
import com.cgvsu.model.ControlPoint;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

import java.util.List;

public class LagrangeCurveRenderer {

    private static final int SCALE = 4;
    private static final double TOLERANCE = 0.25;
    private static final double MIN_STEP = 0.0001;
    private static final double MAX_STEP = 0.1;
    private static final int LINE_COLOR = 0xFF000000;

    public static void draw(GraphicsContext gc, List<ControlPoint> points, double thickness) {
        int width = (int) Math.ceil(gc.getCanvas().getWidth());
        int height = (int) Math.ceil(gc.getCanvas().getHeight());
        if (points.size() < 2 || width <= 0 || height <= 0) {
            return;
        }

        WritableImage image = new WritableImage(width * SCALE, height * SCALE);
        PixelWriter writer = image.getPixelWriter();
        int radius = Math.max(1, (int) Math.round(thickness * SCALE / 2.0));

        PixelDrawer thickDrawer = (x, y, color) -> {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    int px = x + dx;
                    int py = y + dy;
                    if (dx * dx + dy * dy <= radius * radius
                            && px >= 0 && px < width * SCALE
                            && py >= 0 && py < height * SCALE) {
                        writer.setArgb(px, py, color);
                    }
                }
            }
        };

        LagrangeInterpolation interpolation = new LagrangeInterpolation(points);
        double maxT = points.size() - 1;
        ControlPoint previous = interpolation.calculatePoint(0);
        double t = 0;

        while (t < maxT) {
            double step = stepFor(interpolation, t);
            step = Math.min(step, stepFor(interpolation, Math.min(maxT, t + step / 2)));
            step = Math.min(step, stepFor(interpolation, Math.min(maxT, t + step)));
            t = Math.min(maxT, t + step);

            ControlPoint current = interpolation.calculatePoint(t);
            drawClipped(thickDrawer, previous, current, width, height, thickness);
            previous = current;
        }

        downsample(image, gc.getPixelWriter(), width, height);
    }

    private static double stepFor(LagrangeInterpolation interpolation, double t) {
        double step = Math.sqrt(8 * TOLERANCE / interpolation.secondDerivativeLength(t));
        return Math.max(MIN_STEP, Math.min(MAX_STEP, step));
    }

    private static void drawClipped(PixelDrawer pd, ControlPoint a, ControlPoint b,
                                    int width, int height, double margin) {
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        double[] p = {-dx, dx, -dy, dy};
        double[] q = {a.getX() + margin, width + margin - a.getX(),
                a.getY() + margin, height + margin - a.getY()};
        double t0 = 0;
        double t1 = 1;

        for (int i = 0; i < 4; i++) {
            if (p[i] == 0) {
                if (q[i] < 0) {
                    return;
                }
            } else if (p[i] < 0) {
                t0 = Math.max(t0, q[i] / p[i]);
            } else {
                t1 = Math.min(t1, q[i] / p[i]);
            }
        }
        if (t0 > t1) {
            return;
        }

        Rasterization.drawLineBresenham(pd,
                (int) Math.round((a.getX() + t0 * dx) * SCALE),
                (int) Math.round((a.getY() + t0 * dy) * SCALE),
                (int) Math.round((a.getX() + t1 * dx) * SCALE),
                (int) Math.round((a.getY() + t1 * dy) * SCALE),
                LINE_COLOR);
    }

    private static void downsample(WritableImage image, PixelWriter target, int width, int height) {
        PixelReader reader = image.getPixelReader();
        int rowWidth = width * SCALE;
        int[] rows = new int[rowWidth * SCALE];

        for (int y = 0; y < height; y++) {
            reader.getPixels(0, y * SCALE, rowWidth, SCALE,
                    PixelFormat.getIntArgbInstance(), rows, 0, rowWidth);

            for (int x = 0; x < width; x++) {
                int alphaSum = 0;
                for (int dy = 0; dy < SCALE; dy++) {
                    for (int dx = 0; dx < SCALE; dx++) {
                        alphaSum += rows[dy * rowWidth + x * SCALE + dx] >>> 24;
                    }
                }
                int alpha = alphaSum / (SCALE * SCALE);
                target.setArgb(x, y, (alpha << 24) | (LINE_COLOR & 0x00FFFFFF));
            }
        }
    }
}
