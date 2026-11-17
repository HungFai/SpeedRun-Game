package GameFolder.GameObjects.Bullets;
import GameFolder.Game;
import GameFolder.GameObjects.Entities.Entity;
import GameFolder.GameObjects.Entities.Player;
import GameFolder.GameObjects.GameObject;
import GameFolder.Resources.SimpleCanvas;

import java.util.ArrayList;

/**
 * An Energy bullet:
 * Bullet Health/Damage: 30
 * Speed: 5
 * Ignores walls but interacts with everything else
 */
public class EnergyBullet extends Bullet{
    public EnergyBullet(Entity entity){
        super(entity, "GameFolder/PNGs/energybullet.png");
        width = 40;
        height = 40;
        health = 30;
        speed = 4;
    }

    public EnergyBullet(Entity entity, int xOffset, int yOffset){
        super(entity, "GameFolder/PNGs/energybullet.png", xOffset, yOffset);
        width = 40;
        height = 40;
        health = 30;
        speed = 4;
    }

    /**
     * Overrides the super collideWith method so that it will travel through walls
     */
    public void collideWith(GameObject otherObject){
        if (otherObject instanceof Entity otherEntity && otherEntity != entity && (entity instanceof Player || otherObject instanceof Player)){
            otherEntity.takeDamage(health);
            health -= otherEntity.getHealth();
        }
    }

    /**
     * Overrides the super Update method so that it will travel through walls
     */
    public void Update(Game game) {
        move();

        ArrayList<Entity> allEntities = new ArrayList<>(game.currentRoom.entities);
        allEntities.addFirst(game.player);

        for (Entity entity: allEntities){
            if (overlaps(entity) && entity != this.entity){
                collideWith(entity);
            }
        }
    }

    public void draw(SimpleCanvas canvas){
        canvas.drawImage(location.getX(), location.getY(), image, width, height);
    }
}
