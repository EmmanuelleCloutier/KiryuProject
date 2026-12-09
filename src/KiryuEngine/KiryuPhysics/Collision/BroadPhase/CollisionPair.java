package KiryuEngine.KiryuPhysics.Collision.BroadPhase;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.RigidBody;

public class CollisionPair {

    private final RigidBody first;
    private final RigidBody second;

    private Vector3 contactPoint;
    private Vector3 normal;
    private double penetration;

    public CollisionPair(RigidBody first, RigidBody second) {
        this.first = first;
        this.second = second;
    }

    //sets geometric collision information
    public void setCollisionData(
        Vector3 contactPoint,
        Vector3 normal,
        double penetration
    ) {
        this.contactPoint = contactPoint;
        this.normal = normal;
        this.penetration = penetration;
    }

    //getters

    public RigidBody getFirst() {
        return first;
    }

    public RigidBody getSecond() {
        return second;
    }

    public Vector3 getContactPoint() {
        return contactPoint;
    }

    public Vector3 getNormal() {
        return normal;
    }

    public double getPenetration() {
        return penetration;
    }

    //checks if two pairs contain the same rigid bodies
    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof CollisionPair)) {
            return false;
        }

        CollisionPair other = (CollisionPair) obj;

        return (first == other.first && second == other.second)
            || (first == other.second && second == other.first);
    }

    //generates the same hash regardless of body order
    @Override
    public int hashCode() {

        return System.identityHashCode(first)
            ^ System.identityHashCode(second);
    }
}