package com.cgvsu.interpolation;

import com.cgvsu.model.ControlPoint;
import  java.util.List;

public class LagrangeInterpolation {

    private final List<ControlPoint> points;

    public LagrangeInterpolation(List<ControlPoint> points) {
        if (points == null || points.isEmpty()) {
            throw new IllegalArgumentException("Переданы не те значения");
        }

        this.points = points;
    }

    private double calculateBasis(double t, int i) {
        double result = 1.0;

        for (int j = 0; j  < points.size(); j++){
            if (j != i){
                result *= (t - j) / (double) (i - j);
            }
        }
        return result;
    }

    private double calculateX(double t) {
        double result = 0.0;

        for (int i = 0; i < points.size(); i++) {
            double x = points.get(i).getX();
            result += x * calculateBasis(t, i);
        }

        return result;
    }

    private double calculateY(double t) {
        double result = 0.0;

        for (int i = 0; i < points.size(); i++) {
            double y = points.get(i).getY();
            result += y * calculateBasis(t, i);
        }

        return result;
    }

    public ControlPoint calculatePoint(double t) {
        double x = calculateX(t);
        double y = calculateY(t);

        return new ControlPoint(x, y);
    }
}
