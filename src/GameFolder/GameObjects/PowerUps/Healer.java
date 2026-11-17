package GameFolder.GameObjects.PowerUps;

import GameFolder.Game;
import GameFolder.GameObjects.Entities.Player;

public class Healer extends PowerUp{
    private int heal = 20;

    public Healer (int col, int row, boolean respawn){
        super(col, row, "GameFolder/PNGs/healer.png", respawn);
    }

    public void triggerEffect(Game game) {
        game.player.heal(heal);
    }
}
