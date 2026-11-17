package GameFolder;

import GameFolder.GameObjects.Bullets.BulletType;
import GameFolder.GameObjects.Entities.*;
import GameFolder.GameObjects.GameObject;
import GameFolder.GameObjects.PowerUps.EnergyShard;
import GameFolder.GameObjects.PowerUps.Healer;
import GameFolder.GameObjects.PowerUps.PowerUp;
import GameFolder.GameObjects.Terrain.Wall;
import GameFolder.Map.Map;
import GameFolder.Map.Room;
import GameFolder.Resources.*;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;

/** This class represents a generic game on a canvas.  */
public class Game {
    public SimpleCanvas canvas;
    public boolean isVisible;
    public final int UPDATETIME = 13;
    // For Testing
    //public int timer = 0;

    // Low Detail Mode
    public boolean LDM = false;
    private boolean tabReleased = true;

    public int timer = 5 * 60 * 1000;
    public boolean timerCountingDown = false;
    public Map map= new Map();
    public Room currentRoom = map.getCurrentRoom();
    public Player player = map.getPlayer();

    /** Construct a new instance of the game with a given width and height. */
    public Game(int width, int height)
    {
        isVisible = false;
        canvas = new SimpleCanvas(width, height, "Weird Adventure");
        canvas.setBackgroundColor(Color.BLACK);

        // Testing Ground
        /*
        player = new Player(0, 0);
        entities.add(player);
        entities.add(new EnergyTower(7, 14, player, true));
        Location location = new Location(0, 0);
        entities.add(new AngryBomber(player, new ArrayList<>(Arrays.asList(location.convertRowColToLocation(1, 15), location.convertRowColToLocation(8, 15))), true));
        entities.add(new AngryBomber(1, 5, player, true));
        walls.add(new Wall(12, 6));
        walls.add(new Wall(12, 7));
        powerUps.add(new Healer(1, 7, true));
        powerUps.add(new EnergyShard(2, 6));
         */
    }

    /** Draw the state of the game on the canvas. */
    public void draw()
    {
        canvas.clear();
        currentRoom.draw(canvas);

        // Show the window if needs be.
        if (!isVisible) {
            canvas.show();
            isVisible = true;
        }
        else {
            canvas.update();
        }

        // Timer
        canvas.setPenColor(Color.GRAY);
        canvas.drawFilledRectangle(1400, 0, 200, 100);

        canvas.setPenColor(Color.BLACK);
        int minute = timer / 1000 / 60;
        int seconds = (timer - (minute * 60 * 1000)) / 1000;
        int miniseconds = timer - (minute * 60 * 1000 + seconds * 1000);

        String filter0forSeconds = "";
        if (seconds < 10){
            filter0forSeconds = "0";
        }

        canvas.drawStringCentered(1500, 65, minute + ":" + filter0forSeconds + seconds + "." + miniseconds, 50);
    }

    /** Is the game over? */
    private boolean isGameOver() {
        return (player.isDead() || timer <= 0 || player.hasWon());
    }

    /** Start the game running. */
    public void runGame() {
        while (!isGameOver()) {
            // Update the state of the game
            if (timerCountingDown){
                timer -= UPDATETIME;
            }else if (currentRoom == map.roomTimerStart){
                timerCountingDown = true;
            }

            currentRoom.Update(this);
            // For Debugging
            //System.out.println(player.overlaps(gameObjects.get(1)));

            // TP to the next room
            if (player.getCenterX() < 0 && currentRoom.getRoomOnLeft() != null){
                player.tpToOtherSide(canvas);
                currentRoom.reset();
                currentRoom = currentRoom.getRoomOnLeft();

                // Debugging
                System.out.println(map.rooms.indexOf(currentRoom) + 1);

            }else if (player.getCenterX() < 0){
                player.addCannotMoveSides(Direction.LEFT);
            }

            if (player.getCenterX() > canvas.getWidth() && currentRoom.getRoomOnRight() != null){
                player.tpToOtherSide(canvas);
                currentRoom.reset();
                currentRoom = currentRoom.getRoomOnRight();

                // Debugging
                System.out.println(map.rooms.indexOf(currentRoom) + 1);

            }else if (player.getCenterX() > canvas.getWidth()){
                player.addCannotMoveSides(Direction.RIGHT);
            }

            if (player.getCenterY() < 0 && currentRoom.getRoomAbove() != null){
                player.tpToOtherSide(canvas);
                currentRoom.reset();
                currentRoom = currentRoom.getRoomAbove();

                // Debugging
                System.out.println(map.rooms.indexOf(currentRoom) + 1);

            }else{
                player.addCannotMoveSides(Direction.UP);
            }

            if (player.getCenterY() > canvas.getHeight() && currentRoom.getRoomBelow() != null) {
                player.tpToOtherSide(canvas);
                currentRoom.reset();
                currentRoom = currentRoom.getRoomBelow();

                // Debugging
                System.out.println(map.rooms.indexOf(currentRoom) + 1);

            }else{
                player.addCannotMoveSides(Direction.DOWN);
            }


            // Draw the state of the game
            draw();

            // handle mouse
            boolean mouseClicked = handleMouse();

            // handle keyboard
            handleKeyboard(mouseClicked);

            // DEBUGGING
            //System.out.println(player.getBullets());

            // 13 ms ~= 75 fps
            canvas.pause(UPDATETIME);
        }
        // GameFolder.Game is now over,
        // draw the state of the game one last time in case there were any last updates
        draw();

        // game wrapups
        canvas.setPenColor(Color.GRAY);
        canvas.drawFilledRectangle(200, 200, 1200, 500);

        canvas.setPenColor(Color.BLACK);
        if (player.hasWon()) {
            canvas.drawStringCentered(800, 400, "You Won!", 50);
            int minute = timer / 1000 / 60;
            int seconds = (timer - (minute * 60 * 1000)) / 1000;
            int miniseconds = timer - (minute * 60 * 1000 + seconds * 1000);

            String filter0forSeconds = "";
            if (seconds < 10){
                filter0forSeconds = "0";
            }
            canvas.drawStringCentered(800, 500, "Time Remain: " + minute + ":" + filter0forSeconds + seconds + "." + miniseconds, 30);
        }else{
            canvas.drawStringCentered(800, 450, "You Lost!", 50);
        }
    }

    private void handleKeyboard( boolean mouseClicked) {
        if (canvas.isKeyPressed(KeyEvent.VK_UP) || canvas.isKeyPressed(KeyEvent.VK_W)) {
            player.move(Direction.UP);
        }
        if (canvas.isKeyPressed(KeyEvent.VK_DOWN) || canvas.isKeyPressed(KeyEvent.VK_S)) {
            player.move(Direction.DOWN);
        }
        if (canvas.isKeyPressed(KeyEvent.VK_LEFT) || canvas.isKeyPressed(KeyEvent.VK_A)) {
            player.move(Direction.LEFT);
        }
        if (canvas.isKeyPressed(KeyEvent.VK_RIGHT) || canvas.isKeyPressed(KeyEvent.VK_D)) {
            player.move(Direction.RIGHT);
        }
        if (canvas.isKeyPressed(KeyEvent.VK_SPACE) && !mouseClicked){
            player.attack();
        }
        if (canvas.isKeyPressed(KeyEvent.VK_1)){
            player.switchBulletType(BulletType.REGULARBULLET);
        }
        if (canvas.isKeyPressed(KeyEvent.VK_2)){
            player.switchBulletType(BulletType.ENERGYBULLET);
        }
        if (canvas.isKeyPressed(KeyEvent.VK_ESCAPE) && currentRoom == map.rooms.get(0)){
            map.curreentRoom = map.rooms.get(6);
            currentRoom = map.curreentRoom;
            player.setLocationX(800);
            player.setLocationY(450);
        }

        if (canvas.isKeyPressed(KeyEvent.VK_TAB) && tabReleased){
            LDM = !LDM;
            tabReleased = false;
        }else if (!canvas.isKeyPressed(KeyEvent.VK_TAB) && !tabReleased){
            tabReleased = true;
        }
    }

    private boolean handleMouse() {
        double xLocaiton = canvas.getMouseX();
        double yLocaiton = canvas.getMouseY();

        double xDistance = xLocaiton - player.getCenterX();
        double yDistance = yLocaiton - player.getCenterY();

        boolean mouseClicked = canvas.isMousePressed();
        if (mouseClicked) {
            player.attack();
        }

        // Calculate rotation
        double rotation;
        if (xDistance != 0) {
            rotation = Math.atan(yDistance / xDistance);
            rotation *= 180 / Math.PI;

            // Since tangent and arc tangent loops every pi over 2, that means that the output for degree -90 to 90 is equal to -180 to -90 and 90 to 180
            // So to differentiate when xDistance is negative, 180 is subtracted to flip the rotation manually
            if (xDistance < 0){
                rotation -= 180;
            }

        }else{
            if (yDistance < 0){
                rotation = 270;
            }else{
                rotation = 90;
            }
        }
        // Debugging
        //System.out.println(rotation);

        player.setRotation(rotation);
        return mouseClicked;
    }
}
