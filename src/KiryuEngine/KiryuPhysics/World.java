package KiryuEngine.KiryuPhysics;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.Collider;
import KiryuEngine.KiryuPhysics.Collision.Contact;
import KiryuEngine.KiryuPhysics.Collision.Resolver.CollisionResolver;
import KiryuEngine.KiryuPhysics.Constraints.Constraint;
import KiryuEngine.KiryuPhysics.Forces.FrictionGenerator;
import KiryuEngine.KiryuPhysics.Forces.GravityGenerator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import KiryuEngine.KiryuPhysics.Collision.BroadPhase.BroadPhase;
import KiryuEngine.KiryuPhysics.Collision.BroadPhase.CollisionPair;
import KiryuEngine.KiryuPhysics.Collision.NarrowPhase.NarrowPhase;

import java.util.Set;
import java.util.HashSet;

import java.util.ArrayList;

/**
 * This class manages physics applied to any RigidBodies
 * as of right now it also manages collision detection
 */
public class World {

  /**
   * The rigidBodies that are active in the world
   */
  private final ArrayList<RigidBody> rigidBodies = new ArrayList<>();
  /**
   *  Force generator that applies a gravity force to rigidBodies
   */
  private final GravityGenerator gravityGenerator = new GravityGenerator();
  /**
   * force generator that applies friction to RigidBodies
   */
  private static final FrictionGenerator frictionGenerator = new FrictionGenerator();
  /**
   * list of constraints affecting rigidBodies
   */
  private final ArrayList<Constraint> constraints = new ArrayList<>();
  /**
   * Whether the world should have gravity
   */
  private boolean allowGravity = true;


  //BROADCOLLISIONs--------
  //enables the new broad phase collision detection
  private boolean useBroadPhase = false;

  //broad phase collision detection system
  private final BroadPhase broadPhase;


  //potential collision pairs
  private Set<CollisionPair> potentialCollisions =
    new HashSet<>();

  //NARROWCOLLISIONs--------
  //enables the narrow phase collision detection
  private boolean useNarrowPhase = false;

  //narrow phase collision detection system
  private final NarrowPhase narrowPhase = new NarrowPhase();

  //confirmed collision pairs
  private Set<CollisionPair> confirmedCollisions =
      new HashSet<>();


  public World(Vector3 broadPhasePos, float halfSize) {

    this.broadPhase = new BroadPhase(broadPhasePos, halfSize);

  }

  public World() {
    this(Vector3.ZERO_VECTOR.copy(), 2000);
  }


  /*
  * GETTERS
  */
  //region

  /**
   * @return <font color="orange">{@code boolean}</font>
   * - whether the gravity is on or off
   */
  public boolean isGravityAllowed() {
    return allowGravity;
  }

  public static FrictionGenerator getFrictionGenerator(){
    return frictionGenerator;
  }

  //BROADCOLLISIONs--------
  public boolean isBroadPhaseEnabled() {
      return useBroadPhase;
  }

  public BroadPhase getBroadPhase() {
      return broadPhase;
  }

  public Set<CollisionPair> getPotentialCollisions() {
      return new HashSet<>(potentialCollisions);
  }

  //NARROWCOLLISIONs--------
  public boolean isNarrowPhaseEnabled() {
      return useNarrowPhase;
  }

  public NarrowPhase getNarrowPhase() {
      return narrowPhase;
  }

  public Set<CollisionPair> getConfirmedCollisions() {
      return new HashSet<>(confirmedCollisions);
  }

  //endregion

  /*
   * SETTER
   */
  //region

  /**
   *
   * @param bAllowGravity <font color="orange">{@code boolean}</font>
   * - set's if the gravity should be on or off
   */
  public void isGravityAllowed(boolean bAllowGravity) {
    this.allowGravity = bAllowGravity;
  }

  /**
   * toggle's the world's gravity state
   */
  public void toggleGravity(){
    this.allowGravity = !allowGravity;
  }

   //BROADCOLLISIONs--------
   public void setBroadPhaseEnabled(boolean enabled) {
    this.useBroadPhase = enabled;
    potentialCollisions.clear();
  }
  
  //NARROWCOLLISIONs--------
  public void setNarrowPhaseEnabled(boolean enabled) {
      this.useNarrowPhase = enabled;
      potentialCollisions.clear();
      confirmedCollisions.clear();
  }

//endregion

  /**
   * update the physics of this world in order:
   * Rigidbody integration,
   * Collision Check,
   * Solve constraints,
   * Solve collisions
   * @param deltaTime <font color="orange">{@code double}</font>
   * - time elapsed between each frames
   */
  public void updatePhysics(float deltaTime){

    updateRigidBodies(deltaTime);

    checkCollisions();

    updateConstraints();

    resolvePhysics();
  }
  /**
   * resolve the last step of the physics engine
   * and also cleanup any rigidBody that should no longer
   * be active in the world
   */
  private void resolvePhysics(){

    resolveCollisions();

    //remove rigidBodies that should not be active anymore
    rigidBodies.removeIf(RigidBody::isMarkedForDestruction);
  }

  /*
   * RIGIDBODY MANAGEMENT
   */
  //region
  /**
   * Adds a rigid body to this world.
   * @param rigidBody <font color="yellow">{@link RigidBody}</font>
   * - the RigidBody to add
   * @return <font color="orange">{@code boolean}</font>
   * - Whether we added the RigidBody successfully
   */
  public boolean addRigidBody(@NotNull RigidBody rigidBody) {

    if (rigidBodies.contains(rigidBody)) {
      return false;
    }

    return rigidBodies.add(rigidBody);
  }
  /**
   * Removes a rigid body and its associated constraints.
   * @param rigidBody <font color="yellow">{@link RigidBody}</font>
   * - The RigidBody to remove
   * @return <font color="orange">{@code boolean}</font>
   * - Whether we removed the RigidBody successfully
   */
  public boolean removeRigidBody(RigidBody rigidBody){
    if (!rigidBodies.remove(rigidBody)) {
      return false;
    }

    removeConstraint(rigidBody.getCollider());

    return true;
  }
  /**
   * applies forces to each rigidbody in this world
   * and integrates them using Euler's integration
   */
  public void updateRigidBodies(float deltaTime){
    if (rigidBodies.isEmpty()) return;

    for (RigidBody rb : rigidBodies) {

      //we don't need to apply forces to a static RigidBody
      if (rb.isStatic()) {
        continue;
      }

      if (allowGravity) {
        gravityGenerator.applyForce(rb);
      }

      // integrate all forces applied to the RigidBody
      Integrator.integrate(rb, deltaTime);
    }
  }
  //endregion

  /*
   * CONSTRAINTS MANAGEMENT
   */
  //region
  /**
   * Adds a constraint to this world.
   * @param constraint <font color="yellow">{@link Constraint}</font>
   * - the constraint to add
   * @return <font color="orange">{@code boolean}</font>
   * - Whether we added the constraint successfully
   */
  public boolean addConstraint(@NotNull Constraint constraint) {

    if (constraints.contains(constraint)) {
      return false;
    }

    return constraints.add(constraint);
  }
  /**
   * removes a constraint from this world.
   * @param constraint <font color="yellow">{@link Constraint}</font>
   * - the constraint to remove
   * @return <font color="orange">{@code boolean}</font>
   * - Whether we removed the constraint successfully
   */
  public boolean removeConstraint(Constraint constraint){
    return constraints.remove(constraint);
  }
  /**
   * removes all constraints associated with a collider from this world.
   * @param collider <font color="yellow">{@link Collider}</font>
   * - the collider we should remove constraints for
   * @return <font color="orange">{@code boolean}</font>
   * - Whether we removed the constraint successfully
   */
  public boolean removeConstraint(Collider collider){

    return constraints.removeIf(constraint ->
        constraint.getFirst() == collider ||
            constraint.getSecond() == collider
    );
  }
  /**
   * Applies active constraints to the RigidBodies it is
   * linked to
   */
  private void updateConstraints() {
    for (Constraint constraint : constraints) {
      RigidBody first = constraint.getFirst().getRigidBody();
      RigidBody second = constraint.getSecond().getRigidBody();

      //if both are static there's no need to apply constraints
      if (first.isStatic() && second.isStatic()) {
        continue;
      }
      // apply the constraint if the conditions are met
      if (constraint.isConstrained()) {
        constraint.applyConstraint();
      }
    }

    //clean up constraints of ineligible RigidBodies
    constraints.removeIf(constraint ->
        constraint.getFirst().getRigidBody().isStatic()
            && constraint.getSecond().getRigidBody().isStatic()
    );
  }
  //endregion

  /*
   * COLLISION MANAGEMENT
   */
  //region

  //selects the appropriate collision detection system
  public void checkCollisions() {

    if (useBroadPhase) {

        checkBroadPhaseCollisions();

    } else {

        checkLegacyCollisions();
    }
  }

  //detects actual collisions from potential collision pairs
  private void checkNarrowPhaseCollisions() {

      for (CollisionPair pair : potentialCollisions) {

//          Collider first = pair.getFirst().getCollider();
//          Collider second = pair.getSecond().getCollider();
//
//          if (narrowPhase.intersects(first, second)) {
//
//              confirmedCollisions.add(pair);
//          }

        if (narrowPhase.detectCollisions(pair)) {
              confirmedCollisions.add(pair);
          }

      }
  }

  //detects potential collisions using the octree
  private void checkBroadPhaseCollisions() {

      potentialCollisions =
          broadPhase.detectCollisions(rigidBodies);

      confirmedCollisions.clear();

      if (useNarrowPhase) {
          checkNarrowPhaseCollisions();
      }
  }

  

  /**
   * Simple Collision detection
   */
  private void checkLegacyCollisions(){ 

    // right now this O(n^2), which is kinda bad
    // we need to change this for a quad tree at some point

    for (int i = 0; i < rigidBodies.size() - 1 ; i++) {
      for (int j = i + 1; j < rigidBodies.size(); j++) {
        RigidBody first = rigidBodies.get(i);
        RigidBody second = rigidBodies.get(j);

        // Static bodies cannot move, so they don't need to collide with each other.
        if (first.isStatic() && second.isStatic()) {
          continue;
        }
        //if either collider are deactivated, don't check collisions
        if (first.getCollider().isDeactivated()
            || second.getCollider().isDeactivated()) {
          continue;
        }

        double distanceSquared =
            first.getPosition().distanceSquared(second.getPosition());

        double radiusSum =
            first.getCollider().getSize()
                + second.getCollider().getSize();

        if (distanceSquared <= radiusSum * radiusSum) {

          // Store the contact on each non-static body.
          if (!first.isStatic()) {
            first.addContact(
                new Contact(first.getCollider(), second.getCollider())
            );
          }

          if (!second.isStatic()) {
            second.addContact(
                new Contact(second.getCollider(), first.getCollider())
            );
          }
        }
      }
    }
  }
  /**
   * resolving collision for every pair of rigid bodies
   * if they are in contact
   */
  private void resolveCollisions(){

    if (useBroadPhase) {
      if (useNarrowPhase){
        CollisionResolver.resolveContacts(this.confirmedCollisions);
      }
      else {
        CollisionResolver.resolveContacts(this.potentialCollisions);
      }
    } else {

      for (int i = 0; i < rigidBodies.size() - 1; i++) {
        for (int j = i + 1; j < rigidBodies.size(); j++) {
          RigidBody bodyA = rigidBodies.get(i);
          RigidBody bodyB = rigidBodies.get(j);

          Contact contact = findContactBetween(bodyA, bodyB);

          if (contact == null) {
            continue;
          }

          resolveContact(bodyA, bodyB, contact);
        }
      }

      for (RigidBody body : rigidBodies) {
        body.clearContacts();
      }
    }
  }
  /**
   * Find a contact between a pair of RigidBodies
   * @param bodyA <font color="yellow">{@link RigidBody}</font>
   * - first RigidBody of the pair
   * @param bodyB <font color="yellow">{@link RigidBody}</font>
   * - second RigiBody of the pair
   * @return <font color="yellow">{@link Contact}</font>
   * - Contact found
   */
  private @Nullable Contact findContactBetween(RigidBody bodyA, RigidBody bodyB) {
    Contact contact = bodyA.findContact(bodyB);

    return contact != null
        ? contact
        : bodyB.findContact(bodyA);
  }
  /**
   * Resolve a Contact (collision) between a pair of RigidBodies
   * @param bodyA <font color="yellow">{@link RigidBody}</font>
   * - first RigidBody of the pair
   * @param bodyB <font color="yellow">{@link RigidBody}</font>
   * - second RigiBody of the pair
   * @param contact <font color="yellow">{@link Contact}</font>
   * - the contact that needs to be resolved
   */
  private void resolveContact(
      RigidBody bodyA,
      RigidBody bodyB,
      Contact contact
  ) {

    double inverseMassSum = bodyA.getInverseMass() + bodyB.getInverseMass();

    if (inverseMassSum <= 0.0) {
      return;
    }

    resolvePenetration(bodyA, bodyB, contact, inverseMassSum);

    //resolveContactImpulse(bodyA, bodyB, contact, inverseMassSum);

    frictionGenerator.applyForce(bodyA,bodyB,contact);

    bodyA.onCollision(bodyB);
    bodyB.onCollision(bodyA);
  }

  private void resolvePenetration(
      RigidBody bodyA,
      RigidBody bodyB,
      Contact contact,
      double inverseMassSum
  ) {

    double distance = contact.getDistance();

    double minimumDistance =
        bodyA.getCollider().getSize()
            + bodyB.getCollider().getSize();

    double penetration = minimumDistance - distance;

    // Baumgarte stabilization parameters.
    double slop = 0.01;
    double percent = 0.2;

    if (penetration <= slop) {
      return;
    }

    double correctionMagnitude =
        Math.max(penetration - slop, 0.0)  / inverseMassSum * percent;

    Vector3 correction = new Vector3(contact.getNormal())
        .scale(correctionMagnitude);

    // Correct body A.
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
  }

  public void resolveContactImpulse(
      RigidBody bodyA,
      RigidBody bodyB,
      Contact contact,
      double inverseMassSum
  ){
    Vector3 normal = contact.getNormal();

    Vector3 radiusA = new Vector3(contact.getContactPoint())
        .sub(bodyA.getCenterOfMassWorld());

    Vector3 radiusB = new Vector3(contact.getContactPoint())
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

    double restitution = 0.0;

    double impulseMagnitude = Math.max(
        -(1.0 + restitution) * velocityAlongNormal / effectiveInverseMass,
        0.0
    );

    Vector3 impulse = new Vector3(normal)
        .scale(impulseMagnitude);

    applyImpulse(bodyA, bodyB, radiusA, radiusB, impulse);

    contact.setNormalImpulse(impulseMagnitude);

  }

  private void applyImpulse(
      RigidBody bodyA,
      RigidBody bodyB,
      Vector3 radiusA,
      Vector3 radiusB,
      Vector3 impulse
  ) {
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
//endregion

}


