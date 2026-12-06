package KiryuEngine.KiryuPhysics.Collision.BroadPhase;

import KiryuEngine.KiryuPhysics.RigidBody;

public class CollisionPair {

    private final RigidBody first;
    private final RigidBody second;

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