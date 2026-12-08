package Tests;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.RigidBody;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import KiryuEngine.KiryuPhysics.Collision.BroadPhase.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Set;
import java.util.HashSet;

class BroadPhaseTest {

    private static final double EPSILON = 1e-8;

    private BroadPhase broadPhase;

    @BeforeEach
    void setUp() {
        broadPhase = new BroadPhase(
            new Vector3(0, 0, 0),
            1000
        );
    }

    // --------------------------------------------------
    // BOUNDING SPHERE
    // --------------------------------------------------

    @Test
    void boundingSphereHasCorrectRadius() {

        RigidBody body = createBody(0, 0, 0);

        BoundingSphere sphere = new BoundingSphere(body);

        assertEquals(
            Math.sqrt(300),
            sphere.getRadius(),
            EPSILON
        );
    }

    @Test
    void boundingSphereFollowsRigidBody() {

        RigidBody body = createBody(0, 0, 0);

        BoundingSphere sphere = new BoundingSphere(body);

        body.setPosition(new Vector3(10, 20, 30));

        assertEquals(10, sphere.getCenter().x, EPSILON);
        assertEquals(20, sphere.getCenter().y, EPSILON);
        assertEquals(30, sphere.getCenter().z, EPSILON);
    }

    @Test
    void overlappingSpheresIntersect() {

        BoundingSphere first = new BoundingSphere(
            createBody(0, 0, 0)
        );

        BoundingSphere second = new BoundingSphere(
            createBody(10, 0, 0)
        );

        assertTrue(first.intersects(second));
    }

    @Test
    void distantSpheresDoNotIntersect() {

        BoundingSphere first = new BoundingSphere(
            createBody(0, 0, 0)
        );

        BoundingSphere second = new BoundingSphere(
            createBody(100, 0, 0)
        );

        assertFalse(first.intersects(second));
    }

    @Test
    void tangentSpheresIntersect() {

        BoundingSphere first = new BoundingSphere(
            createBody(0, 0, 0)
        );

        BoundingSphere second = new BoundingSphere(
            createBody(first.getRadius() * 2, 0, 0)
        );

        assertTrue(first.intersects(second));
    }

    // --------------------------------------------------
    // COLLISION PAIR
    // --------------------------------------------------

    @Test
    void reversedCollisionPairsAreEqual() {

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(10, 0, 0);

        CollisionPair pairA = new CollisionPair(first, second);
        CollisionPair pairB = new CollisionPair(second, first);

        assertEquals(pairA, pairB);
        assertEquals(pairA.hashCode(), pairB.hashCode());
    }

    @Test
    void duplicateCollisionPairsAreIgnored() {

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(10, 0, 0);

        Set<CollisionPair> pairs = new HashSet<>();

        pairs.add(new CollisionPair(first, second));
        pairs.add(new CollisionPair(second, first));

        assertEquals(1, pairs.size());
    }

    // --------------------------------------------------
    // OCTREE
    // --------------------------------------------------

    @Test
    void octreeSubdividesIntoEightChildren() {

        Octree octree = broadPhase.getOctree();

        octree.insert(new BoundingSphere(
            createBody(-100, -100, -100)
        ));

        octree.insert(new BoundingSphere(
            createBody(100, 100, 100)
        ));

        octree.insert(new BoundingSphere(
            createBody(-100, 100, -100)
        ));

        assertFalse(octree.getRoot().isLeaf());

        assertEquals(
            8,
            octree.getRoot().getChildren().length
        );
    }

    @Test
    void octreeClearRemovesObjectsAndChildren() {

        Octree octree = broadPhase.getOctree();

        octree.insert(new BoundingSphere(
            createBody(0, 0, 0)
        ));

        octree.clear();

        assertTrue(octree.getRoot().isLeaf());
        assertTrue(octree.getRoot().getObjects().isEmpty());
    }

    @Test
    void octreeRejectsObjectsOutsideBounds() {

        Octree octree = broadPhase.getOctree();

        BoundingSphere sphere = new BoundingSphere(
            createBody(2000, 0, 0)
        );

        assertFalse(octree.insert(sphere));
    }

    // --------------------------------------------------
    // BROAD PHASE
    // --------------------------------------------------

    @Test
    void emptyWorldProducesNoCollisions() {

        assertTrue(
            broadPhase.detectCollisions(List.of()).isEmpty()
        );
    }

    @Test
    void singleBodyDoesNotCollideWithItself() {

        RigidBody body = createBody(0, 0, 0);

        assertTrue(
            broadPhase.detectCollisions(List.of(body)).isEmpty()
        );
    }

    @Test
    void distantBodiesProduceNoCollisionPairs() {

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(100, 0, 0);

        Set<CollisionPair> pairs =
            broadPhase.detectCollisions(
                List.of(first, second)
            );

        assertTrue(pairs.isEmpty());
    }

    @Test
    void overlappingBodiesProduceOneCollisionPair() {

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(10, 0, 0);

        Set<CollisionPair> pairs =
            broadPhase.detectCollisions(
                List.of(first, second)
            );

        assertEquals(1, pairs.size());

        assertTrue(
            pairs.contains(new CollisionPair(first, second))
        );
    }

    @Test
    void collisionsAcrossRegionsAreDetected() {

        RigidBody first = createBody(-5, 100, 100);
        RigidBody second = createBody(20, 100, 100);
        RigidBody third = createBody(500, 500, 500);

        Set<CollisionPair> pairs =
            broadPhase.detectCollisions(
                List.of(first, second, third)
            );

        assertFalse(
            broadPhase.getOctree().getRoot().isLeaf()
        );

        assertEquals(1, pairs.size());

        assertTrue(
            pairs.contains(new CollisionPair(first, second))
        );
    }

    @Test
    void movingBodiesUpdatesCollisionPairs() {

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(100, 0, 0);

        List<RigidBody> bodies = List.of(first, second);

        assertTrue(
            broadPhase.detectCollisions(bodies).isEmpty()
        );

        second.setPosition(new Vector3(10, 0, 0));

        assertEquals(
            1,
            broadPhase.detectCollisions(bodies).size()
        );

        second.setPosition(new Vector3(100, 0, 0));

        assertTrue(
            broadPhase.detectCollisions(bodies).isEmpty()
        );
    }

    @Test
    void staticBodiesDoNotCollideWithEachOther() {

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(10, 0, 0);

        first.isStatic(true);
        second.isStatic(true);

        assertTrue(
            broadPhase.detectCollisions(
                List.of(first, second)
            ).isEmpty()
        );
    }

    @Test
    void dynamicBodyCanCollideWithStaticBody() {

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(10, 0, 0);

        second.isStatic(true);

        assertEquals(
            1,
            broadPhase.detectCollisions(
                List.of(first, second)
            ).size()
        );
    }

    @Test
    void deactivatedCollidersAreIgnored() {

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(10, 0, 0);

        second.getCollider().setDeactivated(true);

        assertTrue(
            broadPhase.detectCollisions(
                List.of(first, second)
            ).isEmpty()
        );
    }

    @Test
    void destroyedBodiesAreIgnored() {

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(10, 0, 0);

        second.markForDestruction();

        assertTrue(
            broadPhase.detectCollisions(
                List.of(first, second)
            ).isEmpty()
        );
    }

    // --------------------------------------------------
    // HELPERS
    // --------------------------------------------------

    private RigidBody createBody(
        double x,
        double y,
        double z
    ) {

        return new RigidBody(
            1.0,
            new Vector3(x, y, z),
            new Vector3(),
            new BoxCollider3D(20, 20, 20)
        );
    }
}