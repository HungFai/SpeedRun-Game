package GameFolder.GameObjects.Terrain;

import GameFolder.GameObjects.GameObject;
import GameFolder.Resources.SimpleCanvas;

import java.awt.*;

public class Text extends GameObject {
    private String text;
    private int fontSize = 25;

    public Text(int col, int row, String text){
        super((int) (col * 100 + 100 * .5), (int) (row * 100 + 100 * .5), 100, 100);
        this.text = text;
    }

    public Text(int col, int row, String text, int xOffset, int yOffset){
        super((int) (col * 100 + 100 * .5) + xOffset, (int) (row * 100 + 100 * .5) + yOffset, 100, 100);
        this.text = text;
    }

    public Text(int col, int row, String text, int fontSize){
        super((int) (col * 100 + 100 * .5), (int) (row * 100 + 100 * .5), 100, 100);
        this.text = text;
        this.fontSize = fontSize;
    }

    public Text(int col, int row, String text, int fontSize, int xOffset, int yOffset){
        super((int) (col * 100 + 100 * .5) + xOffset, (int) (row * 100 + 100 * .5) + yOffset, 100, 100);
        this.text = text;
        this.fontSize = fontSize;
    }

    public void draw(SimpleCanvas canvas) {
        canvas.setPenColor(Color.WHITE);
        canvas.drawStringCentered(location.getX(), location.getY(), text, fontSize);
    }
}
