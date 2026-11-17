package GameFolder.Resources;

/**
 *  Represents an (x, y) location.
 */
public class Location {
    private int x, y;

    public Location(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public boolean equals(Location location2) {
        return (x == location2.getX() && y == location2.getY());
    }

    public boolean approxEquals(Location location2){
        return (getDistance(location2) < 10);
    }

    public double getDistance(Location location2){
        return Math.sqrt(Math.pow(location2.getX() - x, 2) + Math.pow(location2.getY() - y, 2));
    }

    public Location convertRowColToLocation(int r, int c){
        return new Location((int) (c * 100 + 100 * .5), (int) (r * 100 + 100 * .5));
    }

    public int getXInCol(){
        return (x - 50) / 100;
    }

    public int getYInRow(){
        return (y - 50) / 100;
    }

    public String toString() {
        return "(" + x + ", " + y + ")";
    }

    public Location clone(){
        return new Location(x, y);
    }

}
