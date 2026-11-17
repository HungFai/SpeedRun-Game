package GameFolder.GameObjects.Entities;
import GameFolder.Game;
import GameFolder.GameObjects.GameObject;
import GameFolder.GameObjects.Terrain.Wall;
import GameFolder.Resources.*;
import GameFolder.GameObjects.Bullets.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Player extends Entity{
    // Winning Codition:
    private boolean hasTouchedAlarmClock = false;

    // Aim Icon
    String aimIconFile = "GameFolder/PNGs/aim.png";

    // Current bullet type
    private BulletType bulletType = BulletType.REGULARBULLET;
    public ArrayList<BulletType> unlockedBulletTypes = new ArrayList<>(List.of(BulletType.REGULARBULLET));

    /**
     *  Initialize the player and its position
     */
    public Player(int row, int col){
        super((int) (col * 100 + 100 * .5), (int) (row * 100 + 100 * .5), 90, "GameFolder/PNGs/player.png", false);
        knockback = 75;
        collisionDamage = 15;
        attackCooldowns = 500;
        currentCooldown = attackCooldowns;

        // For testing
        //health = 0;
    }

    public boolean hasWon(){
        return hasTouchedAlarmClock;
    }

    public void win(){
        hasTouchedAlarmClock = true;
    }

    /**
     * Overrides the super.draw() to switch the drawing order
     */
    public void draw(SimpleCanvas canvas){
        // Calling the draw function of the super class last ensures that the player and the
        // health bar are always drawn on top of the bullets
        //Draw all the bullets
        for (Bullet bullet:bullets){
            bullet.draw(canvas);
        }

        //Draw the image itself
        canvas.drawImage(getLeftX(), getTopY(), imageFilename, width, height);

        // Aim is always drawn last to ensure that it is visible all the time
        canvas.drawImageRotated(location.getX(), location.getY(), aimIconFile, 180, 180, (int) rotation);

        if (!isDead()) {
            //Draw the health bar
            canvas.setPenColor(Color.RED);
            canvas.drawFilledRectangle(getLeftX() + width / 10, getBottomY() + height / 10, width * 4 / 5, height / 15);

            canvas.setPenColor(Color.GREEN);
            canvas.drawFilledRectangle(getLeftX() + width / 10, getBottomY() + height / 10, (int) (((double) (width * 4) / 5) * ((double) health / (double) MAXHEALTH)), height / 15);

            canvas.setPenColor(Color.BLACK);
            canvas.drawRectangle(getLeftX() + width / 10, getBottomY() + height / 10, width * 4 / 5, height / 15);
        }

        // This function is used to test the modified drawImageRotated function for the bullets
        //canvas.drawImageRotated(location.getX(), location.getY(), imageFilename, 90, 90, 0);
    }

    /**
     * Handles Attack
     */
    public void attack(){
        // Debug
        // Check to see if the attack cooldown is 0 first, then create a new bullet depending on what type of bullet the player is on currently
        if (currentCooldown <= 0) {
            if (bulletType == BulletType.REGULARBULLET) {
                bullets.add(new RegularBullet(this));
            }
            else if (bulletType == BulletType.ENERGYBULLET){
                bullets.add(new EnergyBullet(this));
            }

            currentCooldown = attackCooldowns;
        }
    }

    /**
     * switches bullet type
     */
    public void switchBulletType(BulletType newBulletType){
        if (unlockedBulletTypes.contains(newBulletType)) {
            bulletType = newBulletType;

            if (newBulletType == BulletType.REGULARBULLET) {
                attackCooldowns = 750;
            } else if (newBulletType == BulletType.ENERGYBULLET) {
                attackCooldowns = 1000;
            }
        }
    }

    public void tpToOtherSide(SimpleCanvas canvas){
        if (location.getX() < 0){
            location.setX(location.getX() + canvas.getWidth());
        }else if (location.getX() > canvas.getWidth()){
            location.setX(location.getX() - canvas.getWidth());
        }

        if (location.getY() < 0){
            location.setY(location.getY() + canvas.getHeight());
        }else if (location.getY() > canvas.getHeight()){
            location.setY(location.getY() - canvas.getHeight());
        }

        bullets.clear();
    }
}
