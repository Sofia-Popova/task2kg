package com.cgvsu.interpolation;

import com.cgvsu.model.ControlPoint;
import java.util.List;

public class LagrangeInterpolation {

    private final List<ControlPoint> points;

    public LagrangeInterpolation(List<ControlPoint> points) {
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
}
