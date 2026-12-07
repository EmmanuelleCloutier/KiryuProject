package Tests;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.RigidBody;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import KiryuEngine.KiryuPhysics.Collision.BroadPhase.*;
import KiryuEngine.KiryuPhysics.Collision.NarrowPhase.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Set;

class NarrowPhaseTest {

    private static final double EPSILON = 1e-8;

    private NarrowPhase narrowPhase;
    private Plane plane;

    @BeforeEach
    void setUp() {

        narrowPhase = new NarrowPhase();

        plane = new Plane(
            new Vector3(0, 0, 0),
            new Vector3(0, 1, 0)
        );
    }

    // --------------------------------------------------
    // PLANE
    // --------------------------------------------------

    @Test
    void planeNormalIsNormalized() {

        Plane testPlane = new Plane(
            new Vector3(),
            new Vector3(0, 10, 0)
        );

        assertEquals(
            1.0,
            testPlane.getNormal().getLength(),
            EPSILON
        );
    }

    @Test
    void pointAbovePlaneHasPositiveDistance() {

        assertEquals(
            10.0,
            plane.getSignedDistance(new Vector3(0, 10, 0)),
            EPSILON
        );
    }

    @Test
    void pointBelowPlaneHasNegativeDistance() {

        assertEquals(
            -10.0,
            plane.getSignedDistance(new Vector3(0, -10, 0)),
            EPSILON
        );
    }

    @Test
    void pointOnPlaneHasZeroDistance() {

        assertEquals(
            0.0,
            plane.getSignedDistance(new Vector3(10, 0, 10)),
            EPSILON
        );
    }

    @Test
    void closestPointIsProjectedOntoPlane() {

        Vector3 point = new Vector3(5, 10, 15);

        Vector3 closest = plane.getClosestPoint(point);

        assertEquals(5, closest.x, EPSILON);
        assertEquals(0, closest.y, EPSILON);
        assertEquals(15, closest.z, EPSILON);
    }

    @Test
    void pointBelowPlaneHasPenetration() {

        assertEquals(
            5.0,
            plane.getPenetration(new Vector3(0, -5, 0)),
            EPSILON
        );
    }

    @Test
    void pointAbovePlaneHasNoPenetration() {

        assertEquals(
            0.0,
            plane.getPenetration(new Vector3(0, 5, 0)),
            EPSILON
        );
    }

    @Test
    void planeRejectsZeroNormal() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Plane(new Vector3(), new Vector3())
        );
    }

    // --------------------------------------------------
    // PLANE COLLISION
    // --------------------------------------------------

    @Test
    void boxHasEightVertices() {

        BoxCollider3D box = createBox(0, 0, 0);

        assertEquals(
            8,
            PlaneCollision.getBoxVertices(box).size()
        );
    }

    @Test
    void boxVerticesFollowRigidBody() {

        BoxCollider3D box = createBox(10, 20, 30);

        List<Vector3> vertices =
            PlaneCollision.getBoxVertices(box);

        for (Vector3 vertex : vertices) {

            assertEquals(
                10.0,
                Math.abs(vertex.x - 10),
                EPSILON
            );

            assertEquals(
                10.0,
                Math.abs(vertex.y - 20),
                EPSILON
            );

            assertEquals(
                10.0,
                Math.abs(vertex.z - 30),
                EPSILON
            );
        }
    }

    @Test
    void boxAbovePlaneDoesNotIntersect() {

        BoxCollider3D box = createBox(0, 20, 0);

        assertFalse(
            PlaneCollision.intersects(box, plane)
        );
    }

    @Test
    void boxPenetratingPlaneIntersects() {

        BoxCollider3D box = createBox(0, 5, 0);

        assertTrue(
            PlaneCollision.intersects(box, plane)
        );
    }

    @Test
    void boxTouchingPlaneIntersects() {

        BoxCollider3D box = createBox(0, 10, 0);

        assertTrue(
            PlaneCollision.intersects(box, plane)
        );
    }

    @Test
    void penetratingBoxHasFourPenetratingVertices() {

        BoxCollider3D box = createBox(0, 5, 0);

        assertEquals(
            4,
            PlaneCollision.getPenetratingVertices(
                box, plane
            ).size()
        );
    }

    @Test
    void boxBelowPlaneHasEightPenetratingVertices() {

        BoxCollider3D box = createBox(0, -20, 0);

        assertEquals(
            8,
            PlaneCollision.getPenetratingVertices(
                box, plane
            ).size()
        );
    }

    // --------------------------------------------------
    // PROJECTION
    // --------------------------------------------------

    @Test
    void verticesAreCorrectlyProjectedOntoAxis() {

        List<Vector3> vertices = List.of(
            new Vector3(-10, 0, 0),
            new Vector3(0, 5, 0),
            new Vector3(10, 0, 0)
        );

        Projection projection = Projection.project(
            vertices,
            new Vector3(1, 0, 0)
        );

        assertEquals(-10, projection.getMin(), EPSILON);
        assertEquals(10, projection.getMax(), EPSILON);
    }

    @Test
    void overlappingProjectionsIntersect() {

        Projection first = new Projection(0, 10);
        Projection second = new Projection(5, 15);

        assertTrue(first.overlaps(second));
    }

    @Test
    void separatedProjectionsDoNotIntersect() {

        Projection first = new Projection(0, 10);
        Projection second = new Projection(20, 30);

        assertFalse(first.overlaps(second));
    }

    @Test
    void touchingProjectionsIntersect() {

        Projection first = new Projection(0, 10);
        Projection second = new Projection(10, 20);

        assertTrue(first.overlaps(second));
    }

    @Test
    void projectionOverlapHasCorrectDepth() {

        Projection first = new Projection(0, 10);
        Projection second = new Projection(5, 15);

        assertEquals(
            5.0,
            first.getOverlap(second),
            EPSILON
        );
    }

    @Test
    void separatedProjectionsHaveZeroOverlap() {

        Projection first = new Projection(0, 10);
        Projection second = new Projection(20, 30);

        assertEquals(
            0.0,
            first.getOverlap(second),
            EPSILON
        );
    }

    @Test
    void containedProjectionHasCorrectSeparationDepth() {

        Projection first = new Projection(0, 10);
        Projection second = new Projection(2, 4);

        assertEquals(
            4.0,
            first.getOverlap(second),
            EPSILON
        );
    }

    // --------------------------------------------------
    // SAT
    // --------------------------------------------------

    @Test
    void boxHasThreeLocalAxes() {

        BoxCollider3D box = createBox(0, 0, 0);

        assertEquals(
            3,
            SAT.getBoxAxes(box).length
        );
    }

    @Test
    void boxAxesAreNormalized() {

        BoxCollider3D box = createBox(0, 0, 0);

        for (Vector3 axis : SAT.getBoxAxes(box)) {

            assertEquals(
                1.0,
                axis.getLength(),
                EPSILON
            );
        }
    }

    @Test
    void separatingAxesContainNoZeroVectors() {

        BoxCollider3D first = createBox(0, 0, 0);
        BoxCollider3D second = createBox(10, 0, 0);

        List<Vector3> axes =
            SAT.getSeparatingAxes(first, second);

        for (Vector3 axis : axes) {

            assertTrue(
                axis.getLengthSquared() > EPSILON
            );
        }
    }

    @Test
    void overlappingBoxesIntersect() {

        BoxCollider3D first = createBox(0, 0, 0);
        BoxCollider3D second = createBox(10, 0, 0);

        assertTrue(SAT.intersects(first, second));
    }

    @Test
    void distantBoxesDoNotIntersect() {

        BoxCollider3D first = createBox(0, 0, 0);
        BoxCollider3D second = createBox(100, 0, 0);

        assertFalse(SAT.intersects(first, second));
    }

    @Test
    void touchingBoxesIntersect() {

        BoxCollider3D first = createBox(0, 0, 0);
        BoxCollider3D second = createBox(20, 0, 0);

        assertTrue(SAT.intersects(first, second));
    }

    @Test
    void boxesSeparatedOnYAxisDoNotIntersect() {

        BoxCollider3D first = createBox(0, 0, 0);
        BoxCollider3D second = createBox(0, 30, 0);

        assertFalse(SAT.intersects(first, second));
    }

    @Test
    void boxesSeparatedOnZAxisDoNotIntersect() {

        BoxCollider3D first = createBox(0, 0, 0);
        BoxCollider3D second = createBox(0, 0, 30);

        assertFalse(SAT.intersects(first, second));
    }

    @Test
    void collisionDetectionIsSymmetric() {

        BoxCollider3D first = createBox(0, 0, 0);
        BoxCollider3D second = createBox(10, 5, 0);

        assertEquals(
            SAT.intersects(first, second),
            SAT.intersects(second, first)
        );
    }

    // --------------------------------------------------
    // COLLISION DATA
    // --------------------------------------------------

    @Test
    void collisionDataStoresCorrectInformation() {

        BoxCollider3D first = createBox(0, 0, 0);
        BoxCollider3D second = createBox(10, 0, 0);

        CollisionData collision = new CollisionData(
            first,
            second,
            new Vector3(5, 0, 0),
            new Vector3(1, 0, 0),
            10.0
        );

        assertSame(first, collision.getColliderA());
        assertSame(second, collision.getColliderB());

        assertEquals(
            10.0,
            collision.getPenetration(),
            EPSILON
        );

        assertEquals(
            5.0,
            collision.getContactPoint().x,
            EPSILON
        );

        assertEquals(
            1.0,
            collision.getNormal().x,
            EPSILON
        );
    }

    @Test
    void collisionDataNormalIsNormalized() {

        CollisionData collision = new CollisionData(
            createBox(0, 0, 0),
            createBox(10, 0, 0),
            new Vector3(),
            new Vector3(10, 0, 0),
            5.0
        );

        assertEquals(
            1.0,
            collision.getNormal().getLength(),
            EPSILON
        );
    }

    // --------------------------------------------------
    // NARROW PHASE
    // --------------------------------------------------

    @Test
    void overlappingBoxesProduceCollision() {

        BoxCollider3D first = createBox(0, 0, 0);
        BoxCollider3D second = createBox(10, 0, 0);

        assertTrue(
            narrowPhase.intersects(first, second)
        );
    }

    @Test
    void distantBoxesProduceNoCollision() {

        BoxCollider3D first = createBox(0, 0, 0);
        BoxCollider3D second = createBox(100, 0, 0);

        assertFalse(
            narrowPhase.intersects(first, second)
        );
    }

    @Test
    void colliderDoesNotCollideWithItself() {

        BoxCollider3D box = createBox(0, 0, 0);

        assertFalse(
            narrowPhase.intersects(box, box)
        );
    }

    @Test
    void deactivatedCollidersAreIgnored() {

        BoxCollider3D first = createBox(0, 0, 0);
        BoxCollider3D second = createBox(10, 0, 0);

        second.setDeactivated(true);

        assertFalse(
            narrowPhase.intersects(first, second)
        );
    }

    @Test
    void movingBodiesUpdatesCollisionDetection() {

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(100, 0, 0);

        assertFalse(
            narrowPhase.intersects(
                first.getCollider(),
                second.getCollider()
            )
        );

        second.setPosition(new Vector3(10, 0, 0));

        assertTrue(
            narrowPhase.intersects(
                first.getCollider(),
                second.getCollider()
            )
        );

        second.setPosition(new Vector3(100, 0, 0));

        assertFalse(
            narrowPhase.intersects(
                first.getCollider(),
                second.getCollider()
            )
        );
    }

    @Test
    void boxAbovePlaneProducesNoContacts() {

        BoxCollider3D box = createBox(0, 20, 0);

        assertTrue(
            narrowPhase.detectCollisions(box, plane).isEmpty()
        );
    }

    @Test
    void penetratingBoxProducesFourContacts() {

        BoxCollider3D box = createBox(0, 5, 0);

        List<CollisionData> collisions =
            narrowPhase.detectCollisions(box, plane);

        assertEquals(4, collisions.size());
    }

    @Test
    void planeContactsHaveCorrectPenetration() {

        BoxCollider3D box = createBox(0, 5, 0);

        List<CollisionData> collisions =
            narrowPhase.detectCollisions(box, plane);

        assertFalse(collisions.isEmpty());

        for (CollisionData collision : collisions) {

            assertEquals(
                5.0,
                collision.getPenetration(),
                EPSILON
            );
        }
    }

    @Test
    void planeContactsHaveCorrectNormal() {

        BoxCollider3D box = createBox(0, 5, 0);

        List<CollisionData> collisions =
            narrowPhase.detectCollisions(box, plane);

        assertFalse(collisions.isEmpty());

        for (CollisionData collision : collisions) {

            Vector3 normal = collision.getNormal();

            assertEquals(0, normal.x, EPSILON);
            assertEquals(-1, normal.y, EPSILON);
            assertEquals(0, normal.z, EPSILON);
        }
    }

    @Test
    void contactPointsAreLocatedOnPlane() {

        BoxCollider3D box = createBox(0, 5, 0);

        List<CollisionData> collisions =
            narrowPhase.detectCollisions(box, plane);

        assertFalse(collisions.isEmpty());

        for (CollisionData collision : collisions) {

            assertEquals(
                0.0,
                plane.getSignedDistance(
                    collision.getContactPoint()
                ),
                EPSILON
            );
        }
    }

    // --------------------------------------------------
    // BROAD PHASE + NARROW PHASE
    // --------------------------------------------------

    @Test
    void narrowPhaseRejectsBroadPhaseFalsePositive() {

        BroadPhase broadPhase = new BroadPhase(
            new Vector3(),
            1000
        );

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(25, 0, 0);

        Set<CollisionPair> potentialCollisions =
            broadPhase.detectCollisions(
                List.of(first, second)
            );

        assertEquals(1, potentialCollisions.size());

        assertFalse(
            narrowPhase.intersects(
                first.getCollider(),
                second.getCollider()
            )
        );
    }

    @Test
    void narrowPhaseConfirmsBroadPhaseCollision() {

        BroadPhase broadPhase = new BroadPhase(
            new Vector3(),
            1000
        );

        RigidBody first = createBody(0, 0, 0);
        RigidBody second = createBody(10, 0, 0);

        Set<CollisionPair> potentialCollisions =
            broadPhase.detectCollisions(
                List.of(first, second)
            );

        assertEquals(1, potentialCollisions.size());

        assertTrue(
            narrowPhase.intersects(
                first.getCollider(),
                second.getCollider()
            )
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

    private BoxCollider3D createBox(
        double x,
        double y,
        double z
    ) {

        return (BoxCollider3D)
            createBody(x, y, z).getCollider();
    }
}