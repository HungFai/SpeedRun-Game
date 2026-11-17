package GameFolder.GameObjects.Terrain;

import GameFolder.GameObjects.GameObject;

public class Wall extends GameObject {
    public Wall(int col, int row){
        super((int) (col * 100 + 100 * .5), (int) (row * 100 + 100 * .5), 100, 100, "GameFolder/PNGs/wall.png", null);
    }
}
