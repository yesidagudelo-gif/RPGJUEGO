package visual;

import modelo.Personaje;
import java.awt.image.BufferedImage;

public class SpritePersonaje {

    private Personaje personaje;
    private BufferedImage sprite;

    private int x;
    private int y;

    public SpritePersonaje(Personaje personaje,
                           BufferedImage sprite,
                           int x,
                           int y) {

        this.personaje = personaje;
        this.sprite = sprite;

        this.x = x;
        this.y = y;
    }

    public Personaje getPersonaje() {
        return personaje;
    }

    public BufferedImage getSprite() {
        return sprite;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void mover(int dx, int dy) {
        x += dx;
        y += dy;
    }
}