package KiryuEngine.KiryuPhysics.Collision.NarrowPhase;

import KiryuEngine.KiryuMath.Vector3;

import java.util.List;

public class Projection {

    private final double min;
    private final double max;

    public Projection(double min, double max) {
        this.min = min;
        this.max = max;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    //projects all vertices onto an axis
    public static Projection project(
        List<Vector3> vertices, Vector3 axis) {

        if (vertices.isEmpty()) {
            throw new IllegalArgumentException(
                "Vertices cannot be empty."
            );
        }

        if (axis.getLengthSquared() == 0.0) {
            throw new IllegalArgumentException(
                "Projection axis cannot be zero."
            );
        }

        Vector3 normalizedAxis = axis.copy().normalize();

        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;

        for (Vector3 vertex : vertices) {

            double value = vertex.dotProduct(normalizedAxis);

            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        return new Projection(min, max);
    }

    //checks if two projection intervals overlap
    public boolean overlaps(Projection other) {

        return this.max >= other.min
            && other.max >= this.min;
    }

    //computes the minimum separation distance
    public double getOverlap(Projection other) {

        if (!overlaps(other)) {
            return 0.0;
        }

        return Math.min(
            this.max - other.min,
            other.max - this.min
        );
    }
}