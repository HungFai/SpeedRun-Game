package GameFolder.GameObjects.Bullets;
import GameFolder.Game;
import GameFolder.GameObjects.*;
import GameFolder.GameObjects.Entities.*;
import GameFolder.GameObjects.Terrain.Wall;
import GameFolder.Resources.SimpleCanvas;

import java.util.ArrayList;

public abstract class Bullet extends GameObject{
    protected Entity entity;
    protected String image;
    protected int width = 30;
    protected int height = 30;
    protected double rotation;
    protected int health = 30;
    protected int speed = 10;

    // Since the x and y change in the move function is cast as an int, that means that it will be rounded down sometimes, and that might be significant for
    // when the bullets are fired at just a small angle.
    private double unusedXChange = 0;
    private double unusedYChange = 0;

    public Bullet(Entity entity, String image){
        super(entity.getCenterX(), entity.getCenterY());
        this.entity = entity;
        this.image = image;
        rotation = entity.getRotation();
    }

    public Bullet(Entity entity, String image, int xOffset, int yOffSet){
        super(entity.getCenterX() + xOffset, entity.getCenterY() - yOffSet);
        this.entity = entity;
        this.image = image;
        rotation = entity.getRotation();
    }

    // Getters
    public int getWidth(){ return width; }
    public int getHeight(){ return height; }
    public int getX() { return location.getX(); }
    public int getY() { return location.getY(); }

    public void draw(SimpleCanvas canvas){
        // I add to subtract 90 degrees because I forgot that 0 degrees means facing right and I draw all my bullets facing up
        canvas.drawImageRotated(location.getX(), location.getY(), image, width, height, (int) rotation + 90);
    }

    // Damage is done by subtracting the bullets health from the entity's health, anything that does not have a health system, the bullet gets destroyed
    // Also needs to ensure that friendly fire for the enemy is off
    public void collideWith(GameObject otherObject){
        if (otherObject instanceof Entity otherEntity && otherEntity != entity && (entity instanceof Player || otherObject instanceof Player)){
            otherEntity.takeDamage(health);
            health -= otherEntity.getHealth();
        }else{
            health = 0;
        }
    }

    public boolean isDestroyed() {
        return (health <= 0);
    }

    public void move(){
        double xChange = speed * Math.cos(rotation * Math.PI / 180);
        double yChange = speed * Math.sin(rotation * Math.PI / 180);

        location.setX((int) (location.getX() + xChange + unusedXChange));
        location.setY((int) (location.getY() + yChange + unusedYChange));

        // Dealing with unused x and y change, explained why they are here at where these variables are initialized
        if (unusedXChange > 1){
            unusedXChange -= 1;
        }

        if (unusedYChange > 1){
            unusedYChange -= 1;
        }

        if ((int) xChange < xChange){
            unusedXChange += xChange - (int) xChange;
        }

        if ((int) yChange < yChange){
            unusedYChange += yChange - (int) yChange;
        }
    }

    public void Update(Game game) {
        move();

        for (GameObject terrain: game.currentRoom.terrains){
            if (terrain instanceof Wall wall && overlaps(wall)){
                health = 0;
            }
        }

        ArrayList<Entity> allEntities = new ArrayList<>(game.currentRoom.entities);
        allEntities.addFirst(game.player);

        for (Entity entity: allEntities){
            if (overlaps(entity) && entity != this.entity){
                collideWith(entity);
            }
        }
    }
}
