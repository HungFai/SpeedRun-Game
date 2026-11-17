package GameFolder.GameObjects.PowerUps;

import GameFolder.Game;
import GameFolder.GameObjects.Bullets.BulletType;
import GameFolder.GameObjects.Entities.Player;

public class EnergyShard extends PowerUp{
    public EnergyShard(int col, int row){
        super(col, row, "GameFolder/PNGs/energyshard.png", false);
    }

    public void triggerEffect(Game game) {
        game.player.unlockedBulletTypes.add(BulletType.ENERGYBULLET);
    }
}
