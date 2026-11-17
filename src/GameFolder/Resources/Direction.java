package GameFolder.Resources;

public enum Direction {
    UP(0,1),
    DOWN(0,-1),
    LEFT(-1,0),
    RIGHT(1,0);
    private int x,y;

    Direction(int x, int y){
        this.x = x;
        this.y = y;
    }

    public int getXChange(){
        return x;
    }

    public int getYChange(){
        return y;
    }

    public Direction oppositeOf(){
        if (this == Direction.UP){
            return Direction.DOWN;
        }
        if (this == Direction.DOWN){
            return Direction.UP;
        }
        if (this == Direction.LEFT){
            return Direction.RIGHT;
        }
        return Direction.LEFT;
    }

    public boolean equals(Direction direction2){
        return (x == direction2.getXChange() && y == direction2.getYChange());
    }
}
