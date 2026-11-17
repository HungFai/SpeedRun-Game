package GameFolder.GameObjects.PowerUps;

import GameFolder.Game;

public class TimeBuffer extends PowerUp{
    public TimeBuffer(int col, int row){
        super(col, row, "GameFolder/PNGs/timerbuffer.png", false);
    }

    public void triggerEffect(Game game){
        game.timer += 60 * 1000;
    }
}
