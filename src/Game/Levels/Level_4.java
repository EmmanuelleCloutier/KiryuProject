
package Game.Levels;

import Game.codeTP4.TP4GameManager;
import processing.core.PApplet;

public class Level_4 {

    PApplet sketch;


    TP4GameManager gameManager;

    public Level_4(PApplet app) {
        sketch = app;
        gameManager = new TP4GameManager(app);
    }

    public void update(float deltaTime) {
        gameManager.update(deltaTime);
    }

    public void draw() {
        gameManager.draw();
    }

    public void keyPressed(char key) {
        gameManager.switchProjectile();
    }

    public void mousePressed() {
        gameManager.startShoot();
    }

    public void mouseReleased() {
        gameManager.shoot();
    }
}
