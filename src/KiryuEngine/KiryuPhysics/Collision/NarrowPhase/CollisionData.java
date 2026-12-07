package KiryuEngine.KiryuPhysics.Collision.NarrowPhase;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.Collider;

public class CollisionData {

    private final Collider colliderA;
    private final Collider colliderB;

    private final Vector3 contactPoint;
    private final Vector3 normal;

    private final double penetration;

    public CollisionData(
        Collider colliderA,
        Collider colliderB,
        Vector3 contactPoint,
        Vector3 normal,
        double penetration
    ) {
        this.colliderA = colliderA;
        this.colliderB = colliderB;
        this.contactPoint = contactPoint.copy();
        this.normal = normal.copy().normalize();
        this.penetration = penetration;
    }

    public Collider getColliderA() {
        return colliderA;
    }

    public Collider getColliderB() {
        return colliderB;
    }

    public Vector3 getContactPoint() {
        return contactPoint.copy();
    }

    public Vector3 getNormal() {
        return normal.copy();
    }

    public double getPenetration() {
        return penetration;
    }
}