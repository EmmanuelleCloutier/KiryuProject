package KiryuEngine.KiryuPhysics.Collision.NarrowPhase;

import KiryuEngine.KiryuMath.Vector3;

public class Plane {

    private final Vector3 point;
    private final Vector3 normal;

    public Plane(Vector3 point, Vector3 normal) {

        if (normal.getLengthSquared() == 0.0) {
            throw new IllegalArgumentException(
                "Plane normal cannot be zero."
            );
        }

        this.point = point.copy();
        this.normal = normal.copy().normalize();
    }

    public Vector3 getPoint() {
        return point.copy();
    }

    public Vector3 getNormal() {
        return normal.copy();
    }

    //computes the signed distance between a point and the plane
    public double getSignedDistance(Vector3 q) {

        return normal.dotProduct(q.copy().sub(point));
    }

    //computes the closest point on the plane
    public Vector3 getClosestPoint(Vector3 q) {

        double t = getSignedDistance(q);

        return q.copy().sub(normal.copy().scale(t));
    }

    //if a point is below the plane
    public boolean isBelowPlane(Vector3 q) {

        return getSignedDistance(q) < 0.0;
    }

    //computes the penetration depth of a point
    public double getPenetration(Vector3 q) {

        return Math.max(0.0, -getSignedDistance(q));
    }
}