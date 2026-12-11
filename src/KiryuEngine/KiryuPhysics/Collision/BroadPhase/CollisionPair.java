package KiryuEngine.KiryuPhysics.Collision.BroadPhase;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.NarrowPhase.CollisionData;
import KiryuEngine.KiryuPhysics.RigidBody;

public class CollisionPair {

    private final RigidBody first;
    private final RigidBody second;

    private CollisionData collisionData;

    public CollisionPair(RigidBody first, RigidBody second) {
        this.first = first;
        this.second = second;
    }



    //getters

    public RigidBody getFirst() {
        return first;
    }

    public RigidBody getSecond() {
        return second;
    }

    public CollisionData getCollisionData() {
        return collisionData;
    }

    public void setCollisionData(CollisionData collisionData) {
        this.collisionData = collisionData;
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