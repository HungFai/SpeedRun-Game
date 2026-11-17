package GameFolder.GameObjects.Entities;
import GameFolder.Game;
import GameFolder.GameObjects.Bullets.Bullet;
import GameFolder.GameObjects.GameObject;
import GameFolder.GameObjects.Terrain.Wall;
import GameFolder.Resources.*;

import java.awt.*;
import java.util.ArrayList;

public abstract class Entity extends GameObject {
    protected Location spawnLocaiton;

    protected final int MAXHEALTH;
    protected int health;
    protected int speed = 3;
    protected double rotation = 0;

    // The counter speed the other entities experience when colliding with this entity
    protected int knockback = 50;
    protected double currentKnockBack = 0;
    protected Direction knockbackDirection = null;

    // How much damage will the entity deal when they come in contact with another
    protected int collisionDamage = 25;

    // Bullets
    protected ArrayList<Bullet> bullets = new ArrayList<>();
    protected ArrayList<Bullet> trashBullets = new ArrayList<>();

    // Cooldowns
    protected int attackCooldowns = 3000;
    protected int currentCooldown = 1500;
    protected int damageCooldown = 500;
    protected int currentDamageCooldown = 0;

    // Stores any direction that the character cannot move (ex: player touch a wall and is trying to move into the wall)
    protected ArrayList<Direction> cannotMove = new ArrayList<>();

    // Respawn or no when the player reenter the room
    protected final boolean respawn;

    /**
     *  Constructor:
     *  x and y: Integer-The GameFolder.Resources.Location of the Center of the GameFolder.GameObjects.Entities.Entity
     *  Radius: Integer-The Integer Should be 50 * (1/2 Pixels) For Artistic Consistency
     */
    public Entity (int x, int y, int squareLength, boolean respawn){
        super(x, y, squareLength, squareLength);
        health = 100;
        MAXHEALTH = 100;
        spawnLocaiton = new Location(x, y);
        this.respawn = respawn;
    }

    public Entity (int x, int y, int squareLength, String imageFile, boolean respawn){
        super(x, y, squareLength, squareLength, imageFile);
        health = 100;
        MAXHEALTH = 100;
        spawnLocaiton = new Location(x, y);
        this.respawn = respawn;
    }

    public Entity (int x, int y, int squareLength, int maxHealth, boolean respawn){
        super(x, y, squareLength, squareLength);
        health = maxHealth;
        MAXHEALTH = maxHealth;
        spawnLocaiton = new Location(x, y);
        this.respawn = respawn;
    }

    public Entity (int x, int y, int squareLength, int maxHealth, String imageFile, boolean respawn){
        super(x, y, squareLength, squareLength, imageFile);
        health = maxHealth;
        MAXHEALTH = maxHealth;
        spawnLocaiton = new Location(x, y);
        this.respawn = respawn;
    }

    // Getters
    public double getRotation(){
        return rotation;
    }
    public ArrayList<Bullet> getBullets(){
        return bullets;
    }
    public int getHealth() {
        return health;
    }
    public boolean getRespawn() {
        return respawn;
    }

    // Setters
    public void setRotation(double newRotation){ rotation = newRotation; }

    public void addCannotMoveSides(Direction direction){
        if (cannotMove.contains(direction)){
            cannotMove.add(direction);
        }
    }

    /**
     * Reset the entity to its spawn location, clear all bullets, and reset all timers and health
     */
    public void reset(){
        if (!isDead() || respawn) {
            health = MAXHEALTH;
            setLocation(spawnLocaiton.clone());
            currentCooldown = 1500;
            currentDamageCooldown = 0;
        }
        bullets.clear();
    }

    public void heal(int heal){
        health = Math.min(health + heal, MAXHEALTH);
    }
    /**
     * Update every single entity in the map
     */
    public void Update(Game game){
        SimpleCanvas canvas = game.canvas;
        currentCooldown -= game.UPDATETIME;
        currentDamageCooldown -= game.UPDATETIME;
        // Debugging
        // System.out.println(currentCooldown);
        //System.out.println(collisionSide(game.entities.get(1)));

        // Dealing with collision with:
        // Walls
        cannotMove.clear();
        for (GameObject terrain: game.currentRoom.terrains){
            // Debugging
            //System.out.println(collisionSide(wall));

            if (terrain instanceof Wall wall && terrain.getLocation().getDistance(location) < 150) {
                cannotMove.add(collisionSide(wall));
            }
        }

        // Entities
        if (currentKnockBack != 0){
            takeKnockBack(currentKnockBack, 0, knockbackDirection);
        }

        ArrayList<Entity> allEntities = new ArrayList<>(game.currentRoom.entities);
        allEntities.addFirst(game.player);

        for (Entity entity: allEntities){
            Direction collision = collisionSide(entity);
            if (entity != this && collision != null && !entity.isDead() && (this instanceof Player || entity instanceof Player)) {
                takeKnockBack(entity.knockback, entity.collisionDamage, collision.oppositeOf());

                if (!(entity instanceof EnergyTower)) {
                    entity.takeKnockBack(knockback, collisionDamage, collision);
                }else{
                    entity.takeKnockBack(0, collisionDamage, collision);
                }
            }
        }

        for (Bullet bullet: bullets){
            bullet.Update(game);

            if (bullet.getX() + (bullet.getWidth() / 2) < 0 || bullet.getX() - (bullet.getWidth() / 2) > canvas.getWidth()
                    || bullet.getY() + (bullet.getHeight() / 2) < 0 || bullet.getY() - (bullet.getHeight() / 2) > canvas.getHeight()
                    || bullet.isDestroyed()){
                trashBullets.add(bullet);
            }
        }

        bullets.removeAll(trashBullets);
        trashBullets.clear();
    }

    /**
     * Draw the entity and the health bar
     */
    public void draw(SimpleCanvas canvas) {
        // Debugging
        //System.out.println(health + " " + MAXHEALTH + " " + health/MAXHEALTH);

        if (!isDead()) {
            //Draw the health bar
            canvas.setPenColor(Color.RED);
            canvas.drawFilledRectangle(getLeftX() + width / 10, getBottomY() + height / 10, width * 4 / 5, height / 15);

            canvas.setPenColor(Color.GREEN);
            canvas.drawFilledRectangle(getLeftX() + width / 10, getBottomY() + height / 10, (int) (((double) (width * 4) / 5) * ((double) health / (double) MAXHEALTH)), height / 15);

            canvas.setPenColor(Color.BLACK);
            canvas.drawRectangle(getLeftX() + width / 10, getBottomY() + height / 10, width * 4 / 5, height / 15);
        }

        //Draw all the bullets
        for (Bullet bullet:bullets){
            bullet.draw(canvas);
        }

        if (!isDead()) {
            //Draw the image itself
            canvas.drawImage(getLeftX(), getTopY(), imageFilename, width, height);
        }
    }

    public void takeDamage(int damage){
        if (currentDamageCooldown <= 0) {
            health -= damage;
            currentDamageCooldown = damageCooldown;
        }
    }

    public void takeKnockBack(double knockback, int collisionDamage, Direction knockbackDirection){
        takeDamage(collisionDamage);
        currentKnockBack = knockback;
        knockBackMove(knockbackDirection, (int) knockback);

        currentKnockBack *= 0.5;

        // Debugging
        //System.out.println(currentKnockBack);

        if (currentKnockBack < 0.5){
            currentKnockBack = 0;
        }

        this.knockbackDirection = knockbackDirection;
    }

    public boolean isDead() {
        return (health <= 0);
    }
    public boolean emptyBulletArrayList() { return bullets.isEmpty(); }

    /**
     * Moves the entity at the set speed
     */
    public void move(Direction direction){
        if (direction != null && !cannotMove.contains(direction)) {
            location.setX(location.getX() + (direction.getXChange() * speed));
            location.setY(location.getY() + (direction.getYChange() * speed * -1));
        }
    }

    /**
     * Moves the entity at the knockback speed
     */
    public void knockBackMove(Direction direction, int knockbackSpeed){
        if (direction != null && !cannotMove.contains(direction)) {
            location.setX(location.getX() + (direction.getXChange() * knockbackSpeed));
            location.setY(location.getY() + (direction.getYChange() * knockbackSpeed * -1));
        }
    }
}
