package KiryuEngine.KiryuPhysics.Collision.Resolver;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.BroadPhase.CollisionPair;
import KiryuEngine.KiryuPhysics.Collision.NarrowPhase.CollisionData;
import KiryuEngine.KiryuPhysics.RigidBody;
import KiryuEngine.KiryuPhysics.World;

import java.util.Set;

public class CollisionResolver {

  private static final double slop = 0.01;
  private static final double percent = 0.5;

  private static final double restitution = 0.0;


  public static void resolveContacts(Set<CollisionPair> collisionPairs){
    collisionPairs.forEach(CollisionResolver::resolveContact);
  }

  private static void resolveContact(CollisionPair collisionPair){
    RigidBody bodyA = collisionPair.getFirst().getCollider().getRigidBody();
    RigidBody bodyB = collisionPair.getSecond().getCollider().getRigidBody();

    double inverseMassSum = bodyA.getInverseMass() + bodyB.getInverseMass();

    if (inverseMassSum <= 0.0) {
      return;
    }

    //TEMP
    CollisionData data = collisionPair.getCollisionData();


    resolvePenetration(bodyA, bodyB, data, inverseMassSum);

    resolveContactImpulse(bodyA, bodyB, data, inverseMassSum);


    bodyA.onCollision(bodyB);
    bodyB.onCollision(bodyA);
  }

  private static void resolvePenetration(
      RigidBody bodyA,
      RigidBody bodyB,
      CollisionData collisionData,
      double inverseMassSum
  ){

    IO.println("DATA PENETRATION : " + collisionData.getPenetration());
    double penetration = collisionData.getPenetration();
    /*
    Vector3 difference = new Vector3(bodyB.getPosition())
        .sub(bodyA.getPosition());

    double distance = difference.getLength();

    double minimumDistance =
        bodyA.getCollider().getSize()
            + bodyB.getCollider().getSize();

    double penetration = minimumDistance - distance;
    */

    if (penetration <= slop) {
      return;
    }

    double correctionMagnitude =
        Math.max(penetration - slop, 0.0)  / inverseMassSum * percent;

    Vector3 correction = new Vector3(collisionData.getNormal())
        .scale(correctionMagnitude);

    IO.println("Coorection " + new Vector3(correction).scale(bodyB.getInverseMass()));

    // Correct body A.
    if (!bodyA.isStatic()) {
      bodyA.setPosition(
          new Vector3(bodyA.getPosition())
              .add(new Vector3(correction).scale(bodyA.getMass()))
      );
    }

    // Correct body B.
    if (!bodyB.isStatic()) {
      bodyB.setPosition(
          new Vector3(bodyB.getPosition())
              .sub(new Vector3(correction).scale(bodyB.getMass()))
      );
    }

    /**
     *
     if (!bodyA.isStatic()) {
     bodyA.setPosition(
     new Vector3(bodyA.getPosition())
     .sub(new Vector3(correction).scale(bodyA.getInverseMass()))
     );
     }

     // Correct body B.
     if (!bodyB.isStatic()) {
     bodyB.setPosition(
     new Vector3(bodyB.getPosition())
     .add(new Vector3(correction).scale(bodyB.getInverseMass()))
     );
     }


     */


  }

  private static void resolveContactImpulse(
      RigidBody bodyA,
      RigidBody bodyB,
      CollisionData collisionData,
      double inverseMassSum
  ){
    Vector3 normal = collisionData.getNormal();

    Vector3 radiusA = new Vector3(collisionData.getContactPoint())
        .sub(bodyA.getCenterOfMassWorld());

    Vector3 radiusB = new Vector3(collisionData.getContactPoint())
        .sub(bodyB.getCenterOfMassWorld());

    // Relative velocity: B relative to A.
    Vector3 velocityA = new Vector3(bodyA.getLinearVelocity())
        .add(
            new Vector3(bodyA.getAngularVelocity())
                .crossProduct(radiusA)
        );

    Vector3 velocityB = new Vector3(bodyB.getLinearVelocity())
        .add(
            new Vector3(bodyB.getAngularVelocity())
                .crossProduct(radiusB)
        );

    Vector3 relativeVelocity = new Vector3(velocityB).sub(velocityA);

    // Remove the normal component to obtain tangential velocity.
    // this is the velocity tangent to the contact point
    double velocityAlongNormal =
        relativeVelocity.dotProduct(normal);

    if (velocityAlongNormal >= 0.0) {
      return; // Bodies are already separating
    }
    // Angular contribution.
    Vector3 angularA =  bodyA.getInverseInertiaTensor()
        .multiplyVector(new Vector3(radiusA).crossProduct(normal));

    Vector3 angularB = bodyB.getInverseInertiaTensor()
        .multiplyVector(new Vector3(radiusB).crossProduct(normal));

    double angularEffect =
        angularA.crossProduct(radiusA).dotProduct(normal)
            + angularB.crossProduct(radiusB).dotProduct(normal);

    double effectiveInverseMass = inverseMassSum + angularEffect;

    if (effectiveInverseMass <= 0.0) {
      return;
    }

    double impulseMagnitude = Math.max(
        -(1.0 + restitution) * velocityAlongNormal / effectiveInverseMass,
        0.0
    );

    Vector3 impulse = new Vector3(normal)
        .scale(impulseMagnitude);

    applyImpulse(bodyA, bodyB, radiusA, radiusB, impulse);

    applyFriction(bodyA,bodyB,collisionData,impulseMagnitude);

  }

  private static void applyImpulse(
      RigidBody bodyA,
      RigidBody bodyB,
      Vector3 radiusA,
      Vector3 radiusB,
      Vector3 impulse
  ){
    if (!bodyA.isStatic()) {

      bodyA.setLinearVelocity(
          new Vector3(bodyA.getLinearVelocity())
              .sub(new Vector3(impulse).scale(bodyA.getInverseMass()))
      );

      Vector3 angularImpulseA = new Vector3(radiusA)
          .crossProduct(impulse)
          .scale(-1.0);

      bodyA.setAngularVelocity(
          new Vector3(bodyA.getAngularVelocity())
              .add(bodyA.getInverseInertiaTensor()
                  .multiplyVector(angularImpulseA))
      );
    }

    if (!bodyB.isStatic()) {

      bodyB.setLinearVelocity(
          new Vector3(bodyB.getLinearVelocity())
              .add(new Vector3(impulse).scale(bodyB.getInverseMass()))
      );

      Vector3 angularImpulseB = new Vector3(radiusB)
          .crossProduct(impulse);

      bodyB.setAngularVelocity(
          new Vector3(bodyB.getAngularVelocity())
              .add(bodyB.getInverseInertiaTensor()
                  .multiplyVector(angularImpulseB))
      );
    }
  }

  private static void applyFriction(
      RigidBody bodyA,
      RigidBody bodyB,
      CollisionData collisionData,
      double normalImpulse
  ){
    World.getFrictionGenerator().applyForce(
        bodyA,
        bodyB,
        collisionData,
        normalImpulse
    );
  }
}
