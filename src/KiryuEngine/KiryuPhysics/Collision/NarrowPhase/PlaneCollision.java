package KiryuEngine.KiryuPhysics.Collision.NarrowPhase;

import KiryuEngine.KiryuMath.Vector3;

public class PlaneCollision {

    //checks if a point touches or penetrates the plane
    public static boolean intersects(Vector3 point, Plane plane) {

        return plane.getSignedDistance(point) <= 0.0;
    }

    //computes the contact point on the plane
    public static Vector3 getContactPoint(Vector3 point, Plane plane) {

        return plane.getClosestPoint(point);
    }

    //computes the penetration depth
    public static double getPenetration(Vector3 point, Plane plane) {

        return plane.getPenetration(point);
    }
}