package GameFolder.GameObjects.Entities;
import GameFolder.Game;
import GameFolder.Resources.*;
import GameFolder.GameObjects.Bullets.*;

import java.util.ArrayList;

public class EnergyTower extends Entity{
    private int squareLength = 90;
    private int attackRadius = 750;
    private int squareHitbox = squareLength - 4;

    //Player
    private Player player;

    public EnergyTower(int row, int col, Player player, boolean respawn){
        super((int) (col * 100 + 100 * .5), (int) (row * 100 + 100 * .5), 90, 60, "GameFolder/PNGs/energytower.png", respawn);
        this.player = player;
        collisionDamage = 45;
        attackCooldowns = 1500;
    }


    public void attack(){
        // Debugging
        //System.out.println("Attack activated");
        bullets.add(new EnergyBullet(this, -10, 40));
        currentCooldown = attackCooldowns;
    }

    public void Update(Game game){
        SimpleCanvas canvas = game.canvas;
        if (!isDead()) {
            currentDamageCooldown -= game.UPDATETIME;

            int xDistance = player.getCenterX() - location.getX();
            int yDistance = player.getCenterY() - location.getY();
            double distance = Math.sqrt(xDistance * xDistance + yDistance * yDistance);

            // Debugging
            //System.out.println(currentCooldown);
            //System.out.println(Arrays.toString(bullets.toArray()));
            //System.out.println(health);

            // Dealing with collision with:
            // Other gameObjects

            // Entities
            ArrayList<Entity> allEntities = new ArrayList<>(game.currentRoom.entities);
            allEntities.addFirst(game.player);

            for (Entity entity: allEntities){
                Direction collision = collisionSide(entity);
                if (entity != this && collision != null && !entity.isDead() && (entity instanceof Player)) {
                    takeDamage(entity.collisionDamage);
                    entity.takeKnockBack(knockback, collisionDamage, collision.oppositeOf());
                }
            }

            if (currentCooldown > 0) {
                currentCooldown -= game.UPDATETIME;

            } else if (distance < attackRadius) {
                // Calculate rotation so that it is aiming at the player
                if (xDistance != 0) {
                    rotation = Math.atan((double) yDistance / xDistance);
                    rotation *= 180 / Math.PI;

                    // Since tangent and arc tangent loops every pi over 2, that means that the output for degree -90 to 90 is equal to -180 to -90 and 90 to 180
                    // So to differentiate when xDistance is negative, 180 is subtracted to flip the rotation manually
                    if (xDistance < 0) {
                        rotation -= 180;
                    }

                } else {
                    if (yDistance < 0) {
                        rotation = 270;
                    } else {
                        rotation = 90;
                    }
                }

                attack();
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
}
