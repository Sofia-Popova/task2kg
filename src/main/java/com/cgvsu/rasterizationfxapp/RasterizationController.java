package com.cgvsu.rasterizationfxapp;

import com.cgvsu.rasterization.PixelDrawer;
import com.cgvsu.rasterization.Rasterization;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.AnchorPane;

import java.util.ArrayList;
import java.util.List;

public class RasterizationController {

    @FXML
    AnchorPane anchorPane;
    @FXML
    private Canvas canvas;

    private PixelDrawer pd;
    private final List<double[]> points = new ArrayList<>(); // {x, y}

    @FXML
    private void initialize() {
        anchorPane.prefWidthProperty().addListener((ov, oldValue, newValue) -> canvas.setWidth(newValue.doubleValue()));
        anchorPane.prefHeightProperty().addListener((ov, oldValue, newValue) -> canvas.setHeight(newValue.doubleValue()));

        pd = new FXPixelDrawer(canvas.getGraphicsContext2D().getPixelWriter());

        canvas.setOnMouseClicked(mouseEvent -> {
            points.add(new double[]{mouseEvent.getX(), mouseEvent.getY()});
            redraw();
        });
    }

    private void redraw() {
        canvas.getGraphicsContext2D().clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // TODO: интерполяционный полином Лагранжа по точкам из points.
        // Кривую строить ломаной: между соседними вычисленными точками
        // рисовать отрезки через Rasterization.drawLineBresenham(pd, x1, y1, x2, y2, 0xFF000000).
    }
}
