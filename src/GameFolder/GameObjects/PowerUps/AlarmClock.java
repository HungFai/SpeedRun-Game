package GameFolder.GameObjects.PowerUps;

import GameFolder.Game;

public class AlarmClock extends PowerUp{
    public AlarmClock(int col, int row){
        super(col, row, "GameFolder/PNGs/alarm.png", false);
    }

    public void triggerEffect(Game game) {
        game.player.win();
    }
}
