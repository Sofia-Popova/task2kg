package com.cgvsu.interpolation;

import com.cgvsu.model.ControlPoint;
import java.util.List;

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

        for (int j = 0; j < points.size(); j++) {
            if (j != i) {
                result *= (t - j) / (double) (i - j);
            }
        }
        return result;
    }

    private double calculateX(double t) {
        double result = 0.0;

        for (int i = 0; i < points.size(); i++) {
            result += points.get(i).getX() * calculateBasis(t, i);
        }

        return result;
    }

    private double calculateY(double t) {
        double result = 0.0;

        for (int i = 0; i < points.size(); i++) {
            result += points.get(i).getY() * calculateBasis(t, i);
        }

        return result;
    }

    public ControlPoint calculatePoint(double t) {
        return new ControlPoint(calculateX(t), calculateY(t));
    }

    private double SecondDerivative(double t, int i) {
        double value = 1.0;
        double first = 0.0;
        double second = 0.0;

        for (int j = 0; j < points.size(); j++) {
            if (j != i) {
                double factor = (t - j) / (i - j);
                double slope = 1.0 / (i - j);

                //формулы диф
                second = second * factor + 2 * first * slope;
                first = first * factor + value * slope;
                value = value * factor;
            }
        }
        return second;
    }

    public double secondDerivativeLength(double t) {
        double x = 0.0;
        double y = 0.0;

        for (int i = 0; i < points.size(); i++) {
            double basis = SecondDerivative(t, i);

            x += points.get(i).getX() * basis;
            y += points.get(i).getY() * basis;
        }

        return Math.hypot(x, y);
    }
}
