package com.cgvsu.rasterizationfxapp;

import com.cgvsu.rasterization.PixelDrawer;
import com.cgvsu.rasterization.Rasterization;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.AnchorPane;

import java.util.ArrayList;
import java.util.List;
import com.cgvsu.model.ControlPoint;
import com.cgvsu.interpolation.LagrangeInterpolation;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class RasterizationController {

    @FXML
    AnchorPane anchorPane;
    @FXML
    private Canvas canvas;

    private PixelDrawer pd;
    private final List<ControlPoint> points = new ArrayList<>(); // {x, y}

    @FXML
    private void initialize() {
        anchorPane.prefWidthProperty().addListener((ov, oldValue, newValue) -> canvas.setWidth(newValue.doubleValue()));
        anchorPane.prefHeightProperty().addListener((ov, oldValue, newValue) -> canvas.setHeight(newValue.doubleValue()));

        pd = new FXPixelDrawer(canvas.getGraphicsContext2D().getPixelWriter());

        canvas.setOnMouseClicked(mouseEvent -> {
            points.add(new ControlPoint(mouseEvent.getX(), mouseEvent.getY()));
            redraw();
        });
    }

    private void redraw() {
        canvas.getGraphicsContext2D().clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        if (points.isEmpty()) {
            return;
        }
        if (points.size() == 1) {
            drawControlPoints();
            return;
        }
        LagrangeInterpolation interpolation = new LagrangeInterpolation(points);
        double step = 0.01;
        double maxT = points.size() - 1;
        ControlPoint previous = interpolation.calculatePoint(0);
        for (double t = step; t < maxT; t += step) {
            ControlPoint current = interpolation.calculatePoint(t);

            Rasterization.drawLineBresenham(
                    pd,
                    (int) previous.getX(),
                    (int) previous.getY(),
                    (int) current.getX(),
                    (int) current.getY(),
                    0xFF000000
            );

            previous = current;
        }

        ControlPoint last = interpolation.calculatePoint(maxT);

        Rasterization.drawLineBresenham(
                pd,
                (int) previous.getX(),
                (int) previous.getY(),
                (int) last.getX(),
                (int) last.getY(),
                0xFF000000
        );
        drawControlPoints();
    }
    private void drawControlPoints() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        for (ControlPoint point : points) {
            double x = point.getX();
            double y = point.getY();

            gc.setFill(Color.BLACK);
            gc.fillOval(x - 5, y - 5, 10, 10);

            gc.setStroke(Color.BLACK);
            gc.strokeOval(x - 5, y - 5, 10, 10);
        }
    }
}
