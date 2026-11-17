package GameFolder.GameObjects;
import java.awt.*;

import GameFolder.Resources.*;

/** A GameFolder.GameObjects.GameObject represents a generic object on the game canvas.  It could be
 * something that represents you (your character or player), another character who
 * might be a friend or an enemy, or some object in the environment that you might
 * interact with in some way: food, a wall, something you can pick up and carry
 * around, a vehicle you can get in and drive around, a projectile of some sort, etc.
 *
 * Each object has an (x, y) location, an image filename used to display
 * the object on the canvas, a width and height (images will be automatically
 * resized to fit in the width/height dimensions), and a border color.  The border
 * might be used to show some additional information about an object, such as whether
 * it is "on" or "active" or how much energy it has left.  The border color could
 * be used in a variety of different ways, or you can set it to null to hide the border.
 */
public abstract class GameObject {
    /** The location of the CENTER of the object (image). */
    protected Location location;

    /** The image filename to use for this object. */
    protected String imageFilename;

    /** The border color to draw on the image. */
    protected Color borderColor;

    /** The width and height of the image. */
    protected int height, width;

    /** Create a "default" GameFolder.GameObjects.GameObject.  Feel free to change these defaults,
     * or add other constructors to let you set them as arguments.
     */
    public GameObject() {
        location = new Location(0, 0);
        height = 50;
        width = 50;
        borderColor = Color.BLACK;
    }

    public GameObject(int x, int y) {
        location = new Location(x, y);
        height = 50;
        width = 50;
        borderColor = Color.BLACK;
    }

    public GameObject(int x, int y, String imageFile) {
        location = new Location(x, y);
        height = 50;
        width = 50;
        imageFilename = imageFile;
        borderColor = Color.BLACK;
    }

    public GameObject(int x, int y, int width, int height) {
        location = new Location(x, y);
        this.height = height;
        this.width = width;
        borderColor = Color.BLACK;
    }

    public GameObject(int x, int y, int width, int height, String imageFile) {
        location = new Location(x, y);
        this.height = height;
        this.width = width;
        imageFilename = imageFile;
        borderColor = Color.BLACK;
    }

    public GameObject(int x, int y, int width, int height, String imageFile, Color borderColor) {
        location = new Location(x, y);
        this.height = height;
        this.width = width;
        imageFilename = imageFile;
        this.borderColor = borderColor;
    }

    /** GameFolder.GameObjects are drawn as an image with a 2-pixel border.  Feel free to change
     * this code here or override in a subclass.
     */
    public void draw(SimpleCanvas canvas)
    {
        // Can adjust the size of the border with the 2 and 4 below.
        if (borderColor != null) {  // draw if color is not null, otherwise we have no border.
            canvas.setPenColor(borderColor);
            canvas.drawFilledRectangle(getLeftX() - 2, getTopY() - 2, width + 4, height + 4);
        }

        if (imageFilename != null){
            canvas.drawImage(getLeftX(), getTopY(), imageFilename, width, height);
        }
    }

    /**
     * Return the boolean if this GameFolder.GameObjects.GameObject overlaps the other GameFolder.GameObjects.GameObject.
     */
    public boolean overlaps(GameObject other) {
        // Look at the collisionSide method for the detailed explanation, this method is a simpler version of the method below
        return ((getLeftX() <= other.getRightX() && getRightX() > other.getRightX() && getTopY() <= other.getBottomY() && getBottomY() >= other.getTopY())
        || (getRightX() >= other.getLeftX() && getLeftX() <= other.getLeftX() && getTopY() <= other.getBottomY() && getBottomY() >= other.getTopY()));
    }

    /**
     * Returns all sides of the object where it experiences collision, returns null if the object is not in any object or is completely inside another object.
     */
    public Direction collisionSide(GameObject other) {
        Direction collisionSide = null;

        if (other != this) {
        /* This first if statement checks if the object is colliding with the other object on the left.
        The first statement checks if the object's left is left of the other object's right, if so, the object either overlaps the other object in the x-axis or
                is fully left of the other object, to ensure that the object is definitely overlapping the other object in the x-axis, the second statement is made.
           The second statement checks if the object's right is on the right on the other object's left, which proves that the object definitely overlaps the other
                object in the x-axis. Furthermore, it proves that there are some part of the object's right that is not overlapping with the other object's right,
                thus proving that the object is to the right of the other object in this collision. however, these two statements alone does not confirm that the
                object also overlaps the other object in the y-axis.
           The third statement ensures that the object's top is smaller (aka higher because y's are inverted in canvas coordinates) than the other object's bottom,
                which proves a similar conclusion as the first statement but for the y-axis, so the fourth statement is needed to prove that the object overlaps
                with the other object in the y-axis.
           The forth statement is similar to the second statement except for the y-axis and ensures that the the object's bottom is bigger (or lower) than the
                other object's top.
            And only when all four statements are true at the same time, we can confirm that the object is colliding with the other object AND that the object is
            colliding from the right side.
         */
            if (getLeftX() <= other.getRightX() && getRightX() >= other.getRightX() && (getTopY() <= other.getBottomY() && getTopY() >= other.getTopY() || getBottomY() >= other.getTopY() && getBottomY() <= other.getBottomY())) {
                collisionSide = Direction.LEFT;
            }

            // The second if statement goes through the same process as the if statement above but it checks if the object is colliding with the other object on the right instead.
            else if (getRightX() >= other.getLeftX() && getLeftX() <= other.getLeftX() && (getTopY() <= other.getBottomY() && getTopY() >= other.getTopY() || getBottomY() >= other.getTopY() && getBottomY() <= other.getBottomY())) {
                collisionSide = Direction.RIGHT;
            }

            // Debugging
            //System.out.println(collisionSide);

        /* The third and forth if statement repeats the same thing except for the y-axis and checks if the object overlaps the other object above or below the object.
           And also determines what percentage of the side is touching the other object and compare the horizontal directions to the vertical direction
           so that the side with the most percent touching will be the one that will be returned.
         */
            double horizontalSideNotTouching = 0;
            double horizontalPercentageOfSideTouching = 0;

            double verticalSideNotTouching = 0;
            double verticalPercentageOfSideTouching = 0;
            if (collisionSide == Direction.LEFT || collisionSide == Direction.RIGHT){
                if (getTopY() < other.getTopY()){
                    horizontalSideNotTouching += other.getTopY() - getTopY();
                }
                if (getBottomY() > other.getBottomY()){
                    horizontalSideNotTouching += getBottomY() - other.getBottomY();
                }

                horizontalPercentageOfSideTouching = (width - horizontalSideNotTouching) / width;
            }

            if (getTopY() <= other.getBottomY() && getTopY() >= other.getTopY() && (getLeftX() <= other.getRightX() && getLeftX() >= other.getLeftX() || getRightX() >= other.getLeftX() && getRightX() <= other.getRightX())) {
                //Debugging
                //System.out.println("Might Override");
                if (getLeftX() < other.getLeftX()){
                    verticalSideNotTouching += other.getLeftX() - getLeftX();
                }
                if (getRightX() > other.getRightX()){
                    verticalSideNotTouching += getRightX() - other.getRightX();
                }

                verticalPercentageOfSideTouching = (width - verticalSideNotTouching) / width;

                if (collisionSide == null || verticalPercentageOfSideTouching > horizontalPercentageOfSideTouching) {
                    collisionSide = Direction.UP;
                    //System.out.println("Overrided");
                }
            } else if (getBottomY() >= other.getTopY() && getBottomY() <= other.getBottomY() && (getLeftX() <= other.getRightX() && getLeftX() >= other.getLeftX() || getRightX() >= other.getLeftX() && getRightX() <= other.getRightX())) {
                if (getLeftX() < other.getLeftX()){
                    verticalSideNotTouching += other.getLeftX() - getLeftX();
                }
                if (getRightX() > other.getRightX()){
                    verticalSideNotTouching += getRightX() - other.getRightX();
                }

                verticalPercentageOfSideTouching = (width - verticalSideNotTouching) / width;

                if (collisionSide == null || verticalPercentageOfSideTouching > horizontalPercentageOfSideTouching) {
                    collisionSide = Direction.DOWN;
                }
            }
        }

        return collisionSide;
    }

    /** Return true if this point (x, y) is inside the bounds of this GameFolder.GameObjects.GameObject. */
    public boolean isInside(int x, int y) {
        return (x > getLeftX() && x < getRightX() && y > getBottomY() && y < getTopY());
    }

    /** Get the x-coordinate of the left edge of this object. */
    public int getLeftX() {
        return location.getX() - width/2;
    }

    /** Get the x-coordinate of the right edge of this object. */
    public int getRightX() {
        return location.getX() + width/2;
    }

    /** Get the y-coordinate of the top edge of this object. */
    public int getTopY() {
        return location.getY() - height/2;
    }

    /** Get the y-coordinate of the bottom edge of this object. */
    public int getBottomY() {
        return location.getY() + height/2;
    }

    /** Get the x-coordinate of the right edge of this object. */
    public int getCenterX() {
        return location.getX();
    }

    /** Get the y-coordinate of the top edge of this object. */
    public int getCenterY() {
        return location.getY();
    }

    /** Get this GameFolder.GameObjects.GameObject's location. */
    public Location getLocation() {
        return location;
    }

    /** Set this GameFolder.GameObjects.GameObject's location. */
    public void setLocation(Location location) {
        this.location = location;
    }

    /** Set this GameFolder.GameObjects.GameObject's location's x coordinate. */
    public void setLocationX(int x) {
        this.location.setX(x);
    }

    /** Set this GameFolder.GameObjects.GameObject's location's y coordinate. */
    public void setLocationY(int y) {
        this.location.setY(y);
    }

    /** Get this GameFolder.GameObjects.GameObject's image filename. */
    public String getImageFilename() {
        return imageFilename;
    }

    /** Set this GameFolder.GameObjects.GameObject's location. */
    public void setImageFilename(String imageFilename) {
        this.imageFilename = imageFilename;
    }

    /** Get this GameFolder.GameObjects.GameObject's border color.  null indicates no border. */
    public Color getBorderColor() {
        return borderColor;
    }

    /** Set this GameFolder.GameObjects.GameObject's border color.  null indicates no border. */
    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
    }
    
    /** Remove this GameFolder.GameObjects.GameObject's border entirely (equivalent to setting it to null). */
    public void removeBorder() {
        this.borderColor = null;
    }

    /** Get this GameFolder.GameObjects.GameObject's height. */
    public int getHeight() {
        return height;
    }

    /** Set this GameFolder.GameObjects.GameObject's height. */
    public void setHeight(int height) {
        this.height = height;
    }

    /** Get this GameFolder.GameObjects.GameObject's width. */
    public int getWidth() {
        return width;
    }

    /** Set this GameFolder.GameObjects.GameObject's width. */
    public void setWidth(int width) {
        this.width = width;
    }

    /** Converts Pixels to Length */
    public int convertToLength(int pixels){
        return pixels * 10;
    }

    /** Converts Length to Pixels */
    public int convertToPixel(int length){
        return length / 10;
    }
}
