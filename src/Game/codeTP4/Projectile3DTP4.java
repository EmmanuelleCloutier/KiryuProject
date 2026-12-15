package Game.codeTP4;

import KiryuEngine.KiryuMath.Matrix3;
import KiryuEngine.KiryuMath.Quaternion;
import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import KiryuEngine.KiryuPhysics.Collision.Collider;
import KiryuEngine.KiryuPhysics.Collision.Contact;
import KiryuEngine.KiryuPhysics.RigidBody;
import KiryuEngine.KiryuPhysics.World;
import KiryuEngine.KiryuRendering.ThreeDimentional.Mesh;
import KiryuEngine.KiryuRendering.ThreeDimentional.MeshRenderer;
import org.jetbrains.annotations.NotNull;

public class Projectile3DTP4 {

    private final Mesh mesh;
    private RigidBody rigidBody;
    private Vector3 referencePoint; // point utilisé pour dessiner la trajectoire du point de contact

    private Projectile3DTypeTP4 proj_type;


    private class ProjBody extends RigidBody {


        public ProjBody(double mass, @NotNull Vector3 position, @NotNull Vector3 linearVelocity, @NotNull Collider collider, @NotNull Matrix3 inertiaTensor, @NotNull Quaternion qRotation) {
            super(mass, position, linearVelocity, collider, inertiaTensor, qRotation);
        }

        @Override
        public void onCollision(RigidBody other) {

            super.onCollision(other);
            if (!other.isStatic()) {
                Vector3 normal =  new Vector3(other.getPosition()).sub(this.getPosition()).normalize();

                //Calcul de la magnitude
                double MassInverseSum = this.getInverseMass() + other.getInverseMass();
                Vector3 Vrel = this.getLinearVelocity().copy().sub(other.getLinearVelocity());

                double ImpulseStrenght = Vrel.dotProduct(normal) / MassInverseSum;

                this.addImpulse(normal.copy().reverse(), ImpulseStrenght);
                this.addTorque(new Contact(this.getCollider(), other.getCollider()).getContactPoint(), normal.copy().scale(ImpulseStrenght).scale(0.02));
            }
        }
    }

    public Projectile3DTP4(
        Vector3 pos,
        Quaternion rotation,
        Projectile3DTypeTP4 ptype,
        Mesh mesh
    ) {

        this.rigidBody = new ProjBody(ptype.mass,
                pos,
                Vector3.ZERO_VECTOR.copy(),
                new BoxCollider3D(ptype.colliderDim.x, ptype.colliderDim.y, ptype.colliderDim.z),
                ptype.inertiaMatrix,
                rotation);

        this.proj_type = ptype;

        this.mesh = mesh;
    }

    /**
     * Permet de réinitialiser le rigid body
     */
    public void reloadProjectile(World world, Vector3 pos, Quaternion rotation) {

        world.removeRigidBody(this.rigidBody);

        this.rigidBody = new RigidBody(
                proj_type.mass,
                pos,
                Vector3.ZERO_VECTOR.copy(),
                new BoxCollider3D(proj_type.colliderDim.x, proj_type.colliderDim.y, proj_type.colliderDim.z),
                proj_type.inertiaMatrix,
                rotation
        );

    }

    public Vector3 getPos() {
        return this.rigidBody.getPosition();
    }

    public RigidBody getRigidBody() { return rigidBody;}

    public void hit(Vector3 contact, Vector3 force, World world) {

        world.addRigidBody(this.rigidBody);

        addForce(force.scale(400));
        this.rigidBody.addTorque(contact, force);
    }

    public void addForce(Vector3 force) {
        rigidBody.getAccumulatedForce().add(force);
    }

    public void removeProjectile(World world) {
        world.removeRigidBody(this.rigidBody);
    }

    public void drawProjectile(MeshRenderer meshRenderer) {

        meshRenderer.drawMesh(
                this.mesh,
                this.rigidBody.getPosition(),
                this.rigidBody.getQRotation()
        );
    }

    public void setRotation(Quaternion rotation) {
        this.rigidBody.setQRotation(rotation);
    }

    public Quaternion getRotation() {
        return this.rigidBody.getQRotation();
    }

    /**
     * Initialise le point de référence.
     * @param worldPosition Coordonnées globales du point de référence
     */
    public void setReferencePoint(Vector3 worldPosition) {
        referencePoint = new Vector3(worldPosition).sub(getPos());

        referencePoint = rigidBody.getQRotation().inverse().rotate(referencePoint);
    }

    /**
     * Renvoie la position globale du point de référence selon la position et la rotation du projectile.
     * @return Coordonnées du point de référence.
     */
    public Vector3 getReferencePoint() {
        return new Vector3(getPos()).add(rigidBody.getQRotation().rotate(referencePoint));
    }


}
