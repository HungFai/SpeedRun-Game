package GameFolder.GameObjects.Bullets;
import GameFolder.Game;
import GameFolder.GameObjects.Entities.Entity;
import GameFolder.Resources.SimpleCanvas;

/**
 * A regular bullet:
 * Bullet Health/Damage: 15
 * Speed: 10
 * Collides and interacts with all objects
 */
public class RegularBullet extends Bullet{
    public RegularBullet(Entity entity){
        super(entity, "GameFolder/PNGs/RegularBullet.png");
        health = 15;
        speed = 10;
    }

    public RegularBullet(Entity entity, int xOffset, int yOffset){
        super(entity, "GameObjects/PNGs/RegularBullet.png", xOffset, yOffset);
        health = 15;
        speed = 10;
    }
}
