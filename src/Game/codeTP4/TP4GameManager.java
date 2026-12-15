package Game.codeTP4;

import KiryuEngine.KiryuMath.Quaternion;
import KiryuEngine.KiryuMath.Vector3;

import KiryuEngine.KiryuPhysics.World;
import KiryuEngine.KiryuRendering.ThreeDimentional.Mesh;
import KiryuEngine.KiryuRendering.ThreeDimentional.MeshRenderer;
import KiryuEngine.KiryuRendering.ThreeDimentional.OctreeSquaresGenerator;
import KiryuEngine.KiryuRendering.utils.ColoredSquare;
import processing.core.PApplet;
import processing.core.PConstants;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;


public class TP4GameManager {

    private final PApplet sketch;
    private final World world;

    private final int[] score = {0, 0}; //équipe blue : 0, équipe rouge : 1
    private boolean meshThrow = false; //Est ce que un mesh est dans les airs
    private final TerrainTP4 terrain;

    //Mesh
    MeshRenderer meshRenderer;

    //Paramètre initiaux du projectile
    private final Vector3 projectileOrigin; //Position initiale du projectile
    private Vector3 startShootPosition;
    float rotation = 0;

    //Projectile
    private final Projectile3DTP4[] projectiles = new Projectile3DTP4[7]; //projectile lancé
    int currentProjectile = 0;

    //Tracé du projectile
    private final List<Vector3> projectileTrace = new ArrayList<>();
    private int compteur = 0;

    // Récupérateur de carrés pour le tracé de l'octree
    private final Color COLOR_1 = new Color(0, 0, 255, 100);
    private final Color COLOR_2 = new Color(255, 0, 0, 100);
    private final OctreeSquaresGenerator octreeSquares = new OctreeSquaresGenerator(COLOR_1, COLOR_2);

    public TP4GameManager(PApplet sketch) {

        this.sketch = sketch;

        //IO.println(Math.max(sketch.width/2, sketch.height/2)+300);
        world = new World(
                new Vector3(sketch.width/2, sketch.height*0.3, 150),
                Math.max(sketch.width/2, sketch.height/2)+1000
        );

        world.isGravityAllowed(true);

        world.setBroadPhaseEnabled(true);
        world.setNarrowPhaseEnabled(true);


        this.terrain = new TerrainTP4(
            sketch.height*0.95f,
                this.sketch.width,
                600, this.sketch.height, world
        );

        meshRenderer = new MeshRenderer(this.sketch);
        this.projectileOrigin = new Vector3(sketch.width*0.20f,sketch.height/2f, 0);
        setupMesh();

    }

    public void setupMesh(){

        Mesh [] meshs = new Mesh[7];
        Projectile3DTypeTP4[] projectilesType = new Projectile3DTypeTP4[7];

        meshs[0] = new Mesh("src/Game/data/models/cochonet/cochonet.obj");
        meshRenderer.addMesh(meshs[0]);
        projectilesType[0] = Projectile3DTypeTP4.COCHONET;


        meshs[1] = new Mesh("src/Game/data/models/fruit/fruit_blue.obj");
        meshRenderer.addMesh(meshs[1]);
        projectilesType[1] = Projectile3DTypeTP4.FRUIT;

        meshs[2] = new Mesh("src/Game/data/models/fruit/red_fruit.obj");
        meshRenderer.addMesh(meshs[2]);
        projectilesType[2] = Projectile3DTypeTP4.FRUIT;

        meshs[3] = new Mesh("src/Game/data/models/conserve/conserve_blue.obj");
        meshRenderer.addMesh(meshs[3]);
        projectilesType[3] = Projectile3DTypeTP4.CONSERVE;


        meshs[4] = new Mesh("src/Game/data/models/conserve/conserve_red.obj");
        meshRenderer.addMesh(meshs[4]);
        projectilesType[4] = Projectile3DTypeTP4.CONSERVE;

        meshs[5] = new Mesh("src/Game/data/models/chocolat/chocolate_blue.obj");
        meshRenderer.addMesh(meshs[5]);
        projectilesType[5] = Projectile3DTypeTP4.CHOCOLAT;

        meshs[6] = new Mesh("src/Game/data/models/chocolat/chocolate_red.obj");
        meshRenderer.addMesh(meshs[6]);
        projectilesType[6] = Projectile3DTypeTP4.CHOCOLAT;

        for (int i = 0; i < projectiles.length; i++)
            projectiles[i] = new Projectile3DTP4(
                this.projectileOrigin,
                new Quaternion(),
                projectilesType[i],
                meshs[i]
            );

    }

//Update

    public void update(float deltaTime) {


        world.updatePhysics(deltaTime);

        //for (int i = 0; i < projectiles.length; i++) {
        //    projectiles[i].updateProjectile();
        //}

        //Un Projectile est lancé
        if (this.meshThrow) {

            compteur++;
            if (compteur > 100) {
                this.projectileTrace.add(projectiles[currentProjectile-1].getReferencePoint());
            }

            ///A RETIRER QUAND ON AURA MIS 4 RIGIDBODY SUR CHAQUE MUR //TODO
            //On veut lancer le cochonet sur le terrain
            /*
            if (isProjectileOutsideScreen()) {
                currentProjectile -= 1;
                projectiles[currentProjectile].reloadProjectile(
                        world,
                        projectileOrigin,
                        Quaternion.fromAxisAngle(Vector3.UP_VECTOR.copy(), rotation));
                this.meshThrow = false;
            }*/

            if (projectileTrace.size() > 100) {
                this.meshThrow = false;
            }
        }
        if (!this.meshThrow) {
            if (currentProjectile >= projectiles.length) {
                
                this.computeScore();
                this.resetGame();

            }
        }

    }

    /**
     * Détermine l'équipe gagnante et modifie le score en conséquence
     */
    public void computeScore() {
        double minDistance = this.projectiles[0].getPos().distance(this.projectiles[1].getPos());
        int minId = 1;

        for (int i = 2; i < projectiles.length; i++) {
            double dist = this.projectiles[0].getPos().distance(this.projectiles[i].getPos());
            if (dist < minDistance) {
                minDistance = dist;
                minId = i;
            }
        }

        score[(minId+1)%2]++;
    }

    /**
     * Permet de réinitialiser le jeu entre deux parties (n'affecte pas le score)
     */
    public void resetGame() {

        for (Projectile3DTP4 projectile : projectiles) {
            projectile.reloadProjectile(
                world,
                projectileOrigin,
                Quaternion.fromAxisAngle(Vector3.UP_VECTOR.copy(), rotation));
        }
        this.currentProjectile = 0;
    }

//draw

    public void draw() {
        sketch.background(125);
        sketch.lights();

        sketch.camera(
            sketch.width/2f,
                sketch.mouseY,//sketch.height/2f,
            1000,
            sketch.width/2f,
            sketch.height/2f,
            0,
            0,
            1,
            0
        );

        //draw le terrain
        terrain.draw_terrain(sketch);

        //draw the projectiles
        for (int i = 0; i < this.currentProjectile; i++) {
            this.projectiles[i].drawProjectile(this.meshRenderer);
        }
        drawProjBeforeShoot();

        //draw trace
        if (meshThrow) {
            for (Vector3 v : projectileTrace) {
                sketch.pushMatrix();
                sketch.translate((float) v.x, (float) v.y, (float) v.z);
                sketch.fill(255);
                sketch.sphere(2);
                sketch.popMatrix();
            }
        }

        // Représenter l'octree
        List<ColoredSquare> octreeColoredSquares = octreeSquares.getOctreeColoredSquaresOnXY(world.getBroadPhase().getOctree(), -1000);
        for (ColoredSquare square : octreeColoredSquares) {
            float size = (float) square.getSize();
            sketch.pushMatrix();
            sketch.translate(
                    (float) square.getPosition().x,
                    (float) square.getPosition().y,
                    (float) square.getPosition().z
            );
            sketch.fill(square.getColor().getRGB());
            sketch.noStroke();
            sketch.rectMode(PConstants.CENTER);
            sketch.rect(0, 0, size, size);
            sketch.popMatrix();
        }

        //draw the ui
        this.drawUI();
    }

    public void drawUI() {

        sketch.hint(sketch.DISABLE_DEPTH_TEST);
        sketch.camera();
        sketch.ortho();

        //Draw Score
        String scoreText = "Bleu: " + score[0] + " - Rouge: "  + score[1];

        sketch.textSize(32);
        sketch.fill(255);
        sketch.text(scoreText, sketch.width/2f, 32);

        //Tracer la visée
        if (this.startShootPosition != null) {
            sketch.stroke(255);
            sketch.line((float)this.startShootPosition.x, (float)this.startShootPosition.y, sketch.mouseX, sketch.mouseY);
        }

        sketch.hint(sketch.ENABLE_DEPTH_TEST);
    }


    //Input

    public void startShoot() {
        if (!this.meshThrow ) {
            this.startShootPosition = new Vector3(sketch.mouseX, sketch.mouseY, 0);
        }
    }

    //Shoot the projectiles
    public void shoot() {

        if (!this.meshThrow && this.startShootPosition != null) {

            this.projectileTrace.clear();
            this.meshThrow = true;

            //Calcul de la trajectoire
            Vector3 endShootPosition = new Vector3(sketch.mouseX, sketch.mouseY, 0);
            Vector3 shootForce = this.startShootPosition.copy().sub(endShootPosition);
            this.projectiles[currentProjectile].hit(startShootPosition, shootForce, world);
            this.projectiles[currentProjectile].setReferencePoint(startShootPosition);

            this.startShootPosition = null;
            currentProjectile ++;
        }
    }


    public void drawProjBeforeShoot(){

        if (this.currentProjectile < projectiles.length && !meshThrow) {
            if (startShootPosition == null) rotation += 1;
            Quaternion quat = Quaternion.fromAxisAngle(
                    Vector3.UP_VECTOR.copy(),
                    rotation
            );

            this.projectiles[currentProjectile].setRotation(quat);
            this.projectiles[currentProjectile].drawProjectile(this.meshRenderer);
        }

    }

    private boolean isProjectileOutsideScreen() {
        Vector3 position = this.projectiles[currentProjectile-1].getPos();
        //System.out.println(((position.x < 0) || (position.x > sketch.width)) + " pos " + position.toString());
        return (position.x < 0) || (position.x > sketch.width) ||
            position.y < sketch.height || position.y > sketch.height;
    }
}
