package KiryuEngine.KiryuRendering.utils;

import KiryuEngine.KiryuMath.Vector3;

import java.awt.*;

/**
 * Un cercle avec un centre, un rayon et une couleur.
 */
public class ColoredSquare {
    private final Color color;
    private final Vector3 position;
    private final double size;

    public ColoredSquare(Vector3 position, double size, Color color) {
        this.position = position;
        this.size = size;
        this.color = color;
    }

    public Color getColor() {
        return color;
    }

    /**
     * Renvoie la position du centre du carré.
     * @return
     */
    public Vector3 getPosition() {
        return position;
    }

    public double getSize() {
        return size;
    }

    @Override
    public String toString() {
        return "Centre " + position + ", rayon " + size + ", couleur " + color;
    }
}
