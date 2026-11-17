package GameFolder.GameObjects.Entities;
import GameFolder.Game;
import GameFolder.Resources.Direction;
import GameFolder.Resources.Location;
import GameFolder.Resources.SimpleCanvas;

import java.awt.*;
import java.util.ArrayList;

public class AngryBomber extends Entity{
    private int detectionRadius = 500;
    private int attackRadius = 250;

    //Player
    private Player player;

    // LDM
    private boolean LDM = false;

    // Attack State
    private final double detonationSeconds = 3000;
    private double currentTimer = 0;
    private final int explosionDamage = 20;

    // An arrayList containing all the points where the bomber will go around
    private ArrayList<Location> pathPoints = new ArrayList<>();
    private Location currentPoint;
    private int currentPointIndex = 0;
    private final double nextPointCooldown = 2000;
    private double nextPointTimer = 0;


    public AngryBomber(int row, int col, Player player, boolean respawn){
        super((int) (col * 100 + 100 * .5), (int) (row * 100 + 100 * .5), 65, 60,"GameFolder/PNGs/angrybomber.png", respawn);
        speed = 4;
        this.player = player;
        knockback = 35;
        collisionDamage = 15;
    }

    public AngryBomber(Player player, ArrayList<Location> pathPoints, boolean respawn){
        super(pathPoints.getFirst().getX(), pathPoints.getFirst().getY(), 65, 60,"GameFolder/PNGs/angrybomber.png", respawn);
        speed = 4;
        this.player = player;
        this.pathPoints.addAll(pathPoints);
        currentPoint = this.pathPoints.getFirst();

        knockback = 35;
        collisionDamage = 15;
    }

    public void reset(){
        if (!isDead() || respawn) {
            health = MAXHEALTH;
            setLocation(spawnLocaiton.clone());
            currentCooldown = 1500;
            currentDamageCooldown = 0;
            currentTimer = 0;
            currentPointIndex = 0;
            currentPoint = spawnLocaiton;
        }

    }

    public void draw(SimpleCanvas canvas){
        if (!isDead()) {
            if (currentTimer > 0) {
                // Size = 60 (5 lower than the side length so that the circle can start with a bigger area) + the attackRadius subtracting the 60 that will not be
                // affected by the (currentTimer / detonation) to show the progress of the timer
                int circleRadius = (int) (60 + (attackRadius * 2 - 60) * (currentTimer / detonationSeconds));

                // For some reason, this two circles are causing immense frame drop for no appearant reason
                if (!LDM) {
                    canvas.drawImageRotated(location.getX(), location.getY(), "GameFolder/PNGs/Circle25Opacity.png", attackRadius * 2, attackRadius * 2, 0);
                    canvas.drawImageRotated(location.getX(), location.getY(), "GameFolder/PNGs/Circle47Opacity.png", circleRadius, circleRadius, 0);
                }else {
                    // Substitute
                    canvas.setPenColor(Color.ORANGE);
                    canvas.drawCircle(location.getX(), location.getY(), attackRadius);
                    canvas.setPenColor(Color.RED);
                    canvas.drawCircle(location.getX(), location.getY(), circleRadius / 2);
                }

            }
            super.draw(canvas);
        }
    }

    public void move(){
        int xDistance = currentPoint.getX() - location.getX();
        int yDistance = currentPoint.getY() - location.getY();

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
        double xChange = speed * Math.cos(rotation * Math.PI / 180);
        double yChange = speed * Math.sin(rotation * Math.PI / 180);

        // Debugging
        //System.out.println(location.toString() + " " + currentPoint.toString() + " " + rotation);

        // Accounting for walls
        if ((xChange > 0 && cannotMove.contains(Direction.RIGHT)) || (xChange < 0 && cannotMove.contains(Direction.LEFT))){
            xChange = 0;
            if (yChange < 0){
                yChange = -speed;
            }else{
                yChange = speed;
            }
        }

        if ((yChange > 0 && cannotMove.contains(Direction.DOWN)) || yChange < 0 && cannotMove.contains(Direction.UP)){
            yChange = 0;
            if (xChange < 0){
                xChange = -speed;
            }else{
                xChange = speed;
            }
        }

        location.setX((int) (location.getX() + xChange));
        location.setY((int) (location.getY() + yChange));
    }

    public void explode(){
        player.takeDamage(explosionDamage);
        health = 0;
    }

    public void Update(Game game) {
        LDM = game.LDM;
        if (!isDead()) {
            super.Update(game);

            double distance = location.getDistance(player.getLocation());
            // If the timer for exploding reached the detonation requirements, then it will explode
            if (currentTimer >= detonationSeconds) {
                explode();
            }

            // Timer will start counting when the player is within the attack radius, when they are not, the timer will shrink
            if (distance <= attackRadius + ((double) player.getWidth() / 2)) {
                currentTimer += game.UPDATETIME;
            } else {
                currentTimer = Math.max(0, currentTimer - game.UPDATETIME);
            }

            // when player is within detection distance, the mob will stop its prearranged route and go towards the player.
            if (distance < detectionRadius) {
                currentPoint = player.getLocation();
                nextPointTimer = nextPointCooldown;
                move();
            }

            // Everytime the mob reaches a point, it will pause for 2 seconds before going to the next point, if the mob was previously chasing the player, then
            // it will go back to the nearest point and continue there
            else if (nextPointTimer <= 0 && !pathPoints.isEmpty()) {
                move();
                if (currentPoint == player.getLocation()) {
                    int closestLocIndex = 0;
                    double closestLoc = 99999999;

                    for (int i = 0; i < pathPoints.size(); i++) {
                        double dist = pathPoints.get(i).getDistance(location);

                        if (closestLoc > dist) {
                            closestLoc = dist;
                            closestLocIndex = i;
                        }
                    }

                    currentPointIndex = closestLocIndex;
                    currentPoint = pathPoints.get(currentPointIndex);

                } else if (currentPoint.approxEquals(location)) {
                    currentPointIndex++;
                    if (currentPointIndex == pathPoints.size()) {
                        currentPointIndex = 0;
                    }

                    currentPoint = pathPoints.get(currentPointIndex);
                    nextPointTimer = nextPointCooldown;
                }
            } else if (nextPointTimer <= 0) {
                currentPoint = spawnLocaiton;

                if (!currentPoint.approxEquals(location)) {
                    move();
                }

            } else {
                nextPointTimer -= game.UPDATETIME;
            }
        }
    }
}
