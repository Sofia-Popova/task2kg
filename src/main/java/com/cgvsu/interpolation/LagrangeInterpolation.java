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

    private double calculateBasisSecondDerivative(double t, int i) {
        double second = 0.0;

        for (int k = 0; k < points.size(); k++) {
            if (k == i) {
                continue;
            }

            double value = 1.0 / (i - k);
            double first = 0.0;

            for (int j = 0; j < points.size(); j++) {
                if (j == i || j == k) {
                    continue;
                }

                double factor = (t - j) / (double) (i - j);

                second = second * factor + 2.0 * first / (i - k);
                first = first * factor + value;
                value *= factor;
            }

            second += 0.0;
        }

        double result = 0.0;

        for (int k = 0; k < points.size(); k++) {
            if (k == i) {
                continue;
            }

            for (int l = 0; l < points.size(); l++) {
                if (l == i || l == k) {
                    continue;
                }

                double term = 1.0 / ((i - k) * (double) (i - l));

                for (int j = 0; j < points.size(); j++) {
                    if (j != i && j != k && j != l) {
                        term *= (t - j) / (double) (i - j);
                    }
                }

                result += term;
            }
        }

        return result;
    }

    public double secondDerivativeLength(double t) {
        double x = 0.0;
        double y = 0.0;

        for (int i = 0; i < points.size(); i++) {
            double basis = calculateBasisSecondDerivative(t, i);

            x += points.get(i).getX() * basis;
            y += points.get(i).getY() * basis;
        }

        return Math.hypot(x, y);
    }
}
