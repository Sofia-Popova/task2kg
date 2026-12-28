package com.cgvsu.rasterizationfxapp;

import com.cgvsu.model.ControlPoint;
import com.cgvsu.rasterization.LagrangeCurveRenderer;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;

import java.util.Locale;

public class RasterizationController {

    private static final double POINT_RADIUS = 12.0;

    private double lineThickness = 2.0;

    private static final double PANEL_WIDTH = 240.0;

    @FXML
    private AnchorPane anchorPane;

    @FXML
    private Canvas canvas;

    private final TableView<ControlPoint> table = new TableView<>();
    private final TableColumn<ControlPoint, Number> numberColumn = new TableColumn<>("№");
    private final TableColumn<ControlPoint, Double> xColumn = new TableColumn<>("X");
    private final TableColumn<ControlPoint, Double> yColumn = new TableColumn<>("Y");
    private final TextField xField = new TextField();
    private final TextField yField = new TextField();

    private final ObservableList<ControlPoint> points = FXCollections.observableArrayList();

    private int draggedPointIndex = -1;

    private boolean suppressClick = false;

    private double pointOffsetX;
    private double pointOffsetY;

    @FXML
    private void initialize() {

        createPanel();
        initTable();

        points.addListener((ListChangeListener<ControlPoint>) change -> redraw());

        canvas.setManaged(false);
        canvas.widthProperty().bind(anchorPane.widthProperty().subtract(PANEL_WIDTH));
        canvas.heightProperty().bind(anchorPane.heightProperty());
        canvas.widthProperty().addListener((ov, oldValue, newValue) -> redraw());
        canvas.heightProperty().addListener((ov, oldValue, newValue) -> redraw());

        canvas.setOnMousePressed(mouseEvent -> {

            if (mouseEvent.getButton() != MouseButton.PRIMARY) {
                return;
            }

            suppressClick = false;

            int nearestPoint = findNearestPoint(
                    mouseEvent.getX(),
                    mouseEvent.getY()
            );

            if (nearestPoint != -1) {

                draggedPointIndex = nearestPoint;
                table.getSelectionModel().clearAndSelect(nearestPoint);

                ControlPoint point = points.get(nearestPoint);

                pointOffsetX = point.getX() - mouseEvent.getX();
                pointOffsetY = point.getY() - mouseEvent.getY();

                suppressClick = true;
            }
        });

        canvas.setOnMouseDragged(mouseEvent -> {

            if (draggedPointIndex != -1) {

                double newX = mouseEvent.getX() + pointOffsetX;
                double newY = mouseEvent.getY() + pointOffsetY;

                points.set(
                        draggedPointIndex,
                        new ControlPoint(newX, newY)
                );

                table.getSelectionModel().clearAndSelect(draggedPointIndex);

                suppressClick = true;
            }
        });

        canvas.setOnMouseReleased(mouseEvent -> {
            draggedPointIndex = -1;
        });

        canvas.setOnMouseClicked(mouseEvent -> {

            if (mouseEvent.getButton() == MouseButton.SECONDARY) {

                int nearestPoint = findNearestPoint(
                        mouseEvent.getX(),
                        mouseEvent.getY()
                );

                if (nearestPoint != -1) {
                    points.remove(nearestPoint);
                }

                return;
            }

            if (mouseEvent.getButton() == MouseButton.PRIMARY && mouseEvent.isStillSincePress()) {

                if (suppressClick) {
                    suppressClick = false;
                    return;
                }

                points.add(
                        new ControlPoint(
                                mouseEvent.getX(),
                                mouseEvent.getY()
                        )
                );
            }
        });

        canvas.setOnScroll(scrollEvent -> {

            if (scrollEvent.isControlDown()) {

                if (scrollEvent.getDeltaY() > 0) {
                    lineThickness = Math.min(10.0, lineThickness + 0.5);
                } else {
                    lineThickness = Math.max(1.0, lineThickness - 0.5);
                }

                redraw();
                scrollEvent.consume();
            }
        });
    }

    private void createPanel() {
        numberColumn.setPrefWidth(40);
        xColumn.setPrefWidth(90);
        yColumn.setPrefWidth(90);
        table.getColumns().add(numberColumn);
        table.getColumns().add(xColumn);
        table.getColumns().add(yColumn);
        table.setEditable(true);
        VBox.setVgrow(table, Priority.ALWAYS);

        xField.setPromptText("X");
        yField.setPromptText("Y");
        xField.setPrefWidth(108);
        yField.setPrefWidth(108);

        Button addButton = new Button("Добавить точку");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(event -> addFromFields());

        Button removeButton = new Button("Удалить выбранную");
        removeButton.setMaxWidth(Double.MAX_VALUE);
        removeButton.setOnAction(event -> removeSelected());

        VBox panel = new VBox(8, table, new HBox(8, xField, yField), addButton, removeButton);
        panel.setPadding(new Insets(8));
        panel.setPrefWidth(PANEL_WIDTH);
        AnchorPane.setTopAnchor(panel, 0.0);
        AnchorPane.setBottomAnchor(panel, 0.0);
        AnchorPane.setRightAnchor(panel, 0.0);
        anchorPane.getChildren().add(panel);
    }

    private void initTable() {
        table.setItems(points);

        numberColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(table.getItems().indexOf(cell.getValue()) + 1));
        xColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getX()));
        yColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getY()));

        StringConverter<Double> converter = new StringConverter<>() {
            @Override
            public String toString(Double value) {
                return value == null ? "" : String.format(Locale.US, "%.2f", value);
            }

            @Override
            public Double fromString(String text) {
                return parse(text);
            }
        };
        xColumn.setCellFactory(TextFieldTableCell.forTableColumn(converter));
        yColumn.setCellFactory(TextFieldTableCell.forTableColumn(converter));

        xColumn.setOnEditCommit(event -> {
            Double x = event.getNewValue();
            if (x != null) {
                points.set(event.getTablePosition().getRow(), new ControlPoint(x, event.getRowValue().getY()));
            }
            table.refresh();
        });
        yColumn.setOnEditCommit(event -> {
            Double y = event.getNewValue();
            if (y != null) {
                points.set(event.getTablePosition().getRow(), new ControlPoint(event.getRowValue().getX(), y));
            }
            table.refresh();
        });

        table.getSelectionModel().selectedIndexProperty().addListener((ov, oldValue, newValue) -> redraw());
    }

    private static Double parse(String text) {
        try {
            double value = Double.parseDouble(text.trim().replace(',', '.'));
            return Double.isFinite(value) ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void addFromFields() {
        Double x = parse(xField.getText());
        Double y = parse(yField.getText());
        if (x != null && y != null) {
            points.add(new ControlPoint(x, y));
            xField.clear();
            yField.clear();
        }
    }

    private void removeSelected() {
        int index = table.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            points.remove(index);
        }
    }

    private int findNearestPoint(double x, double y) {

        int nearestIndex = -1;
        double minDistance = POINT_RADIUS;

        for (int i = 0; i < points.size(); i++) {

            ControlPoint point = points.get(i);

            double dx = point.getX() - x;
            double dy = point.getY() - y;

            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance <= minDistance) {
                minDistance = distance;
                nearestIndex = i;
            }
        }

        return nearestIndex;
    }

    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        LagrangeCurveRenderer.draw(gc, points, lineThickness);
        drawControlPoints();
    }
    private void drawControlPoints() {

        GraphicsContext gc = canvas.getGraphicsContext2D();

        int selected = table.getSelectionModel().getSelectedIndex();

        for (int i = 0; i < points.size(); i++) {
            ControlPoint point = points.get(i);
            gc.setFill(i == selected ? Color.RED : Color.BLACK);
            gc.fillOval(point.getX() - 5, point.getY() - 5, 10, 10);
        }
    }
}
