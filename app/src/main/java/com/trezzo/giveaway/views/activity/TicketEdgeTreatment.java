package com.trezzo.giveaway.views.activity;

import com.google.android.material.shape.EdgeTreatment;
import com.google.android.material.shape.ShapePath;

public class TicketEdgeTreatment extends EdgeTreatment {

    private final float radius;

    public TicketEdgeTreatment(float radius) {
        this.radius = radius;
    }

    @Override
    public void getEdgePath(float length, float center, float interpolation, ShapePath shapePath) {

        float cutRadius = radius * interpolation;

        // Left straight
        shapePath.lineTo(center - cutRadius, 0);

        // Cut (semi-circle inward)
        shapePath.addArc(
                center - cutRadius,
                -cutRadius,
                center + cutRadius,
                cutRadius,
                180,
                -180
        );

        // Right straight
        shapePath.lineTo(length, 0);
    }
}