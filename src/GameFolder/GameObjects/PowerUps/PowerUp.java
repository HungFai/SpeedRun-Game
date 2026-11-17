package GameFolder.GameObjects.PowerUps;

import GameFolder.Game;
import GameFolder.GameObjects.Entities.Player;
import GameFolder.GameObjects.GameObject;
import GameFolder.Resources.SimpleCanvas;

public abstract class PowerUp extends GameObject {
    boolean respawn;
    boolean isUsed = false;

    public PowerUp(int col, int row, String imageFile, boolean respawn){
        super((int) (col * 100 + 100 * .5), (int) (row * 100 + 100 * .5), 90, 90, imageFile, null);
        this.respawn = respawn;
    }


    // Getter
    public boolean getRespawn() {
        return respawn;
    }
    public boolean isUsed(){
        return isUsed;
    }

    /**
     * What the powerup will do to the player depends on what it is, but every powerup must have one
     */
    public abstract void triggerEffect(Game game);

    /**
     * Override the draw function from GameObject with a simpler version of draw.
     */
    public void draw(SimpleCanvas canvas){
        if (!isUsed){
            canvas.drawImageRotated(location.getX(), location.getY(), imageFilename, width, height, 0);
        }
    }

    /**
     * Keeps checking if the player is touching the powerup
     */
    public void Update(Game game){
        if (game.player.overlaps(this) && !isUsed){
            triggerEffect(game);
            isUsed = true;
        }
    }

    /**
     * Reset and respawn if respawn is true
     */
    public void reset(){
        if (respawn){
            isUsed = false;
        }
    }
}
