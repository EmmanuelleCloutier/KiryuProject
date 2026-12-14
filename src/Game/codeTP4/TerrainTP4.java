package Game.codeTP4;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import KiryuEngine.KiryuPhysics.Collision.Collider;
import KiryuEngine.KiryuPhysics.RigidBody;
import KiryuEngine.KiryuPhysics.World;
import org.jetbrains.annotations.NotNull;
import processing.core.PApplet;



public class TerrainTP4 {

    float y; //Position en hauteur du terrain
    float depth;
    float width;
    float height = 50;

    //Plane sol;
    RigidBody sol;
    RigidBody plafond;
    RigidBody mur_droit;
    RigidBody mur_gauche;
    RigidBody mur_face;
    RigidBody mur_derriere;
    //Plane [] mur = new Plane[4];


    private class Mur extends RigidBody {

        float restitution = 0.5f;
        float rotation_restitution = 0.7f;
        int sens = 1;
        int axe = 0; //0 pour y, 1 pour x, 2 pour z

        public Mur(double mass, @NotNull Vector3 position, @NotNull Vector3 linearVelocity, @NotNull Collider collider, int sens, int axe) {
            super(mass, position, linearVelocity, collider);
            this.sens = sens;
            this.axe = axe;
        }


        @Override
        public void onCollision(RigidBody other) {
            //System.out.println("OOOOOKKKKK " + sens);

            switch (axe) {
                case 0: {

                    if (sens*other.getLinearVelocity().y > 0) {
                        if (sens > 1) {
                            other.setLinearVelocity(new Vector3(other.getLinearVelocity().x * (restitution / 2), -other.getLinearVelocity().y * restitution, other.getLinearVelocity().z * (restitution / 2)));
                        } else {
                            other.setLinearVelocity(new Vector3(other.getLinearVelocity().x, -other.getLinearVelocity().y * restitution, other.getLinearVelocity().z));
                        }
                    }
                    break;
                }
                case 1: {
                    if (sens*other.getLinearVelocity().x > 0) {
                        other.setLinearVelocity(new Vector3(-other.getLinearVelocity().x*restitution, other.getLinearVelocity().y, other.getLinearVelocity().z));
                    }
                    break;
                }
                case 2: {
                    if (sens*other.getLinearVelocity().z > 0) {
                        other.setLinearVelocity(new Vector3(other.getLinearVelocity().x, other.getLinearVelocity().y, -other.getLinearVelocity().z*restitution));
                    }
                    break;
                }


            }
            other.setAngularVelocity(new Vector3(other.getAngularVelocity().x*rotation_restitution, other.getAngularVelocity().y*rotation_restitution, other.getAngularVelocity().z*rotation_restitution));


        }


    }

    public TerrainTP4(float y, float width, float depth, float sketchHeight, World world) {
        this.y = y;
        this.width = width;
        this.depth = depth;

        /*
        this.sol = new Plane(
                new Vector3(width/2, this.y, 0),
                new Vector3(0,-1,0));
        */
        this.sol = new Mur(
                1,
                new Vector3(width/2, this.y, 0),
                Vector3.ZERO_VECTOR.copy(),
                new BoxCollider3D(width,  height, depth), 1, 0);

        sol.isStatic(true);
        sol.isAffectedByGravity(false);
        world.addRigidBody(sol);

        this.plafond = new Mur(
                1,
                new Vector3(width/2, 0, 0),
                Vector3.ZERO_VECTOR.copy(),
                new BoxCollider3D(width,  height, depth), -1, 0);

        plafond.isStatic(true);
        plafond.isAffectedByGravity(false);

        world.addRigidBody(plafond);

        this.mur_gauche = new Mur(
                1,
                new Vector3(0, sketchHeight/2, 0),
                Vector3.ZERO_VECTOR.copy(),
                new BoxCollider3D(height,  sketchHeight, depth), -1, 1);

        mur_gauche.isStatic(true);
        mur_gauche.isAffectedByGravity(false);

        world.addRigidBody(mur_gauche);

        this.mur_droit = new Mur(
                1,
                new Vector3(width, sketchHeight/2, 0),
                Vector3.ZERO_VECTOR.copy(),
                new BoxCollider3D(height,  sketchHeight, depth), 1, 1);

        mur_droit.isStatic(true);
        mur_droit.isAffectedByGravity(false);

        world.addRigidBody(mur_droit);

        this.mur_face = new Mur(
                1,
                new Vector3(width/2, sketchHeight/2, -depth/2),
                Vector3.ZERO_VECTOR.copy(),
                new BoxCollider3D(width,  sketchHeight, height), -1, 2);

        mur_face.isStatic(true);
        mur_face.isAffectedByGravity(false);

        world.addRigidBody(mur_face);

        this.mur_derriere = new Mur(
                1,
                new Vector3(width/2, sketchHeight/2, depth/2),
                Vector3.ZERO_VECTOR.copy(),
                new BoxCollider3D(width,  sketchHeight, height), 1, 2);

        mur_derriere.isStatic(true);
        mur_derriere.isAffectedByGravity(false);

        world.addRigidBody(mur_derriere);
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
        return pos.y > this.y - 50;

    }

}
