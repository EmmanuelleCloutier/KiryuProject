package Game.codeTP4;

import KiryuEngine.KiryuMath.Matrix3;
import KiryuEngine.KiryuMath.Quaternion;
import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import KiryuEngine.KiryuPhysics.Collision.Collider;
import KiryuEngine.KiryuPhysics.Collision.NarrowPhase.NarrowPhase;
import KiryuEngine.KiryuPhysics.Collision.NarrowPhase.Plane;
import KiryuEngine.KiryuPhysics.RigidBody;
import KiryuEngine.KiryuPhysics.World;
import org.jetbrains.annotations.NotNull;
import processing.core.PApplet;



public class TerrainTP4 {

    float y; //Position en hauteur du terrain
    float depth;
    float width;
    float height = 20;

    //Plane sol;
    RigidBody sol;
    Plane [] mur = new Plane[4];


    public class Sol extends RigidBody {

        public Sol(double mass, @NotNull Vector3 position, @NotNull Vector3 linearVelocity, @NotNull Collider collider, @NotNull Matrix3 inertiaTensor, @NotNull Quaternion qRotation) {
            super(mass, position, linearVelocity, collider, inertiaTensor, qRotation);
        }

        public Sol(double mass, @NotNull Vector3 position, @NotNull Vector3 linearVelocity, @NotNull Collider collider) {
            super(mass, position, linearVelocity, collider);
        }

        public Sol(double mass, Collider collider) {
            super(mass, collider);
        }

        @Override
        public void onCollision(RigidBody other) {
            System.out.println("OOOOOKKKKK");
        }


    }

    public TerrainTP4(float y, float width, float depth, World world) {
        this.y = y;
        this.width = width;
        this.depth = depth;

        /*
        this.sol = new Plane(
                new Vector3(width/2, this.y, 0),
                new Vector3(0,-1,0));
        */
        this.sol = new Sol(
                1,
                new Vector3(width/2, this.y, 0),
                Vector3.ZERO_VECTOR.copy(),
                new BoxCollider3D(width,  height, depth));

        sol.isStatic(true);
        sol.isAffectedByGravity(false);
        world.addRigidBody(sol);


        this.mur[0] = new Plane(
        new Vector3(0, this.y, 0),
                new Vector3(1,0,0)
        ); //Mur gauche

        this.mur[1] = new Plane(
                new Vector3(width, this.y, 0),
                new Vector3(-1,0,0)
        ); //Mur droit

        this.mur[2] = new Plane(
                new Vector3(width/2, this.y, depth/2),
                new Vector3(0,0,-1)
        ); //Mur derrière

        this.mur[3] = new Plane(
                new Vector3(width/2, this.y, -depth/2),
                new Vector3(0,0,1)
        ); //Mur devant
    }

    public void draw_terrain(PApplet sketch) {

        sketch.pushMatrix();

        sketch.stroke(255);

        sketch.translate((float)sol.getPosition().x, (float)sol.getPosition().y, (float)sol.getPosition().z);
        //sketch.translate(width/2, this.y, 0);
        sketch.fill(0,100,0);
        sketch.box(width, height, depth);

        sketch.popMatrix();

    }

    /**
     * Renvoi si le projectile a touché ou dépassé le sol
     * @param pos : la position du projectile
     * @return
     */
    public boolean checkOnGround(Vector3 pos) {
        return pos.y > this.y;

    }

    /*
    public Plane getSol() {
        return sol;
    }*/

    /**
     * Retourne le premier plan du terrain avec lequel la box intersect
     */
    public Plane intersect(NarrowPhase np, BoxCollider3D boxCollider) {

        for (int i = 0; i < mur.length; i++) {
            if (np.intersects(boxCollider, mur[i])) {
                //System.out.println("mur : " + i);
                return mur[i];
            }
        }

        /*
        if (np.intersects(boxCollider, sol)) {
            //System.out.println("sol");
            return sol;
        }
        */
        return null;
    }
}
