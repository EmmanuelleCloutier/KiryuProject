package KiryuEngine.KiryuRendering.utils;

import KiryuEngine.KiryuMath.Vector3;

import java.awt.*;

/**
 * Un cercle avec un centre, un rayon et une couleur.
 */
public class ColoredSphere {
    private final Color color;
    private final Vector3 center;
    private final double radius;

    public ColoredSphere(Vector3 center, double radius, Color color) {
        this.center = center;
        this.radius = radius;
        this.color = color;
    }

    public Color getColor() {
        return color;
    }

    public Vector3 getCenter() {
        return center;
    }

    public double getRadius() {
        return radius;
    }

    @Override
    public String toString() {
        return "Centre " + center + ", rayon " + radius + ", couleur " + color;
    }
}
