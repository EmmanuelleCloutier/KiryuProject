package Game.codeTP4;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import KiryuEngine.KiryuPhysics.Collision.NarrowPhase.Plane;
import KiryuEngine.KiryuPhysics.RigidBody;
import processing.core.PApplet;

public class TerrainTP4 {

    float y; //Position en hauteur du terrain
    float depth;
    float width;
    float height = 20;

    Plane sol;

    public TerrainTP4(float y, float width, float depth) {
        this.y = y;
        this.width = width;
        this.depth = depth;

        Plane sol = new Plane(
                new Vector3(width/2, this.y, 0),
                new Vector3(0,-1,0));
    }

    public void draw_terrain(PApplet sketch) {

        sketch.pushMatrix();

        sketch.stroke(255);

        sketch.translate(width/2, this.y, 0);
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

    public Plane getSol() {
        return sol;
    }
}
