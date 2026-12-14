package KiryuEngine.KiryuPhysics.Collision.BroadPhase;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.NarrowPhase.CollisionData;
import KiryuEngine.KiryuPhysics.RigidBody;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import KiryuEngine.KiryuPhysics.Collision.Collider;


import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class BroadPhase {

    private final Octree octree;

    private final List<BoundingSphere> boundingSpheres =
        new ArrayList<>();

    public BroadPhase(Vector3 center, double halfSize) {

        this.octree = new Octree(center, halfSize);
    }

    //detects potential collisions between rigid bodies
    public Set<CollisionPair> detectCollisions(
        List<RigidBody> rigidBodies
    ) {

        Set<CollisionPair> collisionPairs = new HashSet<>();

        //update bounding spheres
        updateBoundingSpheres(rigidBodies);

        //rebuild the octree
        octree.rebuild(boundingSpheres);

        //search for potential collisions
        for (BoundingSphere sphere : boundingSpheres) {

            List<BoundingSphere> candidates =
                octree.query(sphere);

            for (BoundingSphere other : candidates) {

                RigidBody first = sphere.getRigidBody();
                RigidBody second = other.getRigidBody();

                RigidBody bodyA = sphere.getRigidBody();
                RigidBody bodyB = other.getRigidBody();

                if (bodyA == bodyB) {
                    continue;
                }
                if (bodyA.isStatic() && bodyB.isStatic()) {
                    continue;
                }

                CollisionPair pair = new CollisionPair(bodyA, bodyB);
                if (!collisionPairs.add(pair)) {
                    continue; // Already in set with canonical (first, second) order
                }

                Vector3 difference = new Vector3(second.getPosition())
                    .sub(first.getPosition());

                double distance = difference.getLength();
                Vector3 normal = new Vector3();
                // Avoid an undefined collision normal.
                if (distance < 1e-8) {
                    continue;
                }

                normal.set(difference);
                normal.scale(1.0 / distance);


                Vector3 contactPoint = new Vector3(
                    first.getPosition())
                        .add(new Vector3(normal)
                            .scale(first.getCollider().getSize())
                        );

                CollisionData data = new CollisionData(
                    first.getCollider(),
                    second.getCollider(),
                    contactPoint,
                    normal,
                    distance
                );

                pair.setCollisionData(data);

            }
        }

        return collisionPairs;
    }

    //creates bounding spheres for eligible rigid bodies
    private void updateBoundingSpheres(
        List<RigidBody> rigidBodies
    ) {

        boundingSpheres.clear();

        for (RigidBody body : rigidBodies) {

            Collider collider = body.getCollider();

            //ignore inactive bodies
            if (body.isMarkedForDestruction()
                || collider == null
                || collider.isDeactivated()) {

                continue;
            }

            //only support 3D boxes for now
            if (!(collider instanceof BoxCollider3D)) {
                continue;
            }

            boundingSpheres.add(
                new BoundingSphere(body)
            );
        }
    }

    //getters

    public Octree getOctree() {
        return octree;
    }

    public List<BoundingSphere> getBoundingSpheres() {
        return new ArrayList<>(boundingSpheres);
    }
}