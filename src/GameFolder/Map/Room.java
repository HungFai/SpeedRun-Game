package GameFolder.Map;
import GameFolder.Game;
import GameFolder.GameObjects.Bullets.Bullet;
import GameFolder.GameObjects.Entities.Entity;
import GameFolder.GameObjects.Entities.Player;
import GameFolder.GameObjects.GameObject;
import GameFolder.GameObjects.PowerUps.PowerUp;
import GameFolder.GameObjects.Terrain.Wall;
import GameFolder.Resources.SimpleCanvas;

import java.util.ArrayList;

/**
 * A Room repersents a full screen which contains everything, walls, entities which holds bullets, powerups, etc.
 * Each room has its own unique layout and are connected with other rooms as well
 */
public class Room {
    private Room roomAbove;
    private Room roomBelow;
    private Room roomOnLeft;
    private Room roomOnRight;

    private Player player;

    // Array Lists sparating walls/text, entities, and powerups
    public ArrayList<GameObject> terrains = new ArrayList<>();
    public ArrayList<Entity> entities = new ArrayList<>();
    private  ArrayList<Entity> trashEntities = new ArrayList<>();
    private ArrayList<PowerUp> powerUps = new ArrayList<>();

    public Room(Player player){
        this.player = player;
    }

    public Room(Room roomAbove, Room roomBelow, Room roomOnLeft, Room roomOnRight, Player player){
        this.roomAbove = roomAbove;
        this.roomBelow = roomBelow;
        this.roomOnLeft = roomOnLeft;
        this.roomOnRight = roomOnRight;

        this.player = player;
    }

    // Getters
    public Room getRoomAbove() {
        return roomAbove;
    }
    public Room getRoomBelow() {
        return roomBelow;
    }
    public Room getRoomOnLeft() {
        return roomOnLeft;
    }
    public Room getRoomOnRight() {
        return roomOnRight;
    }
    public Player getPlayer() {
        return player;
    }

    // Setters
    public void setRoomAbove(Room roomAbove) {
        this.roomAbove = roomAbove;
    }
    public void setRoomBelow(Room roomBelow) {
        this.roomBelow = roomBelow;
    }
    public void setRoomOnLeft(Room roomOnLeft) {
        this.roomOnLeft = roomOnLeft;
    }
    public void setRoomOnRight(Room roomOnRight) {
        this.roomOnRight = roomOnRight;
    }

    public void addObject(GameObject gameObject){
        if (gameObject instanceof Entity e && !(gameObject instanceof Player)){
            entities.add(e);
        }else if (gameObject instanceof PowerUp p){
            powerUps.add(p);
        }else if (gameObject instanceof Bullet){
            System.out.println("Trying to add bullets into the room, cannot do that");
        }else{
            terrains.add(gameObject);
        }
    }

    public void draw(SimpleCanvas canvas){
        // Draw all the walls in the game
        for (GameObject terrain: terrains){
            terrain.draw(canvas);
        }

        // Draw all the powerups next
        for (PowerUp powerup: powerUps){
            powerup.draw(canvas);
        }

        // Draw all the entities except for the player
        for (Entity entity: entities){
            entity.draw(canvas);
        }

        // Draw the player last
        player.draw(canvas);
    }

    /**
     * Reset everything in the room, except for those that cannot respawn, they are gone forever
     */
    public void reset() {
        for (Entity entity:entities){
            entity.reset();
        }

        for (PowerUp powerup: powerUps){
            powerup.reset();
        }
    }

    /**
     * Update everything in the room
     */
    public void Update(Game game){
        for (Entity entity: entities){
            entity.Update(game);

            if (entity.isDead() && entity.emptyBulletArrayList() && !entity.getRespawn()){
                trashEntities.add(entity);
            }
        }

        for (PowerUp powerUp: powerUps){
            powerUp.Update(game);
        }

        entities.removeAll(trashEntities);
        trashEntities.clear();

        player.Update(game);
    }
}
