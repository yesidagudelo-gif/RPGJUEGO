package visual;

import modelo.Personaje;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;

public class SpritePersonaje {

    public static final int RIGHT = 0;
    public static final int LEFT = 1;
    public static final int UP = 2;
    public static final int DOWN = 3;

    private Personaje personaje;
    private Map<Personaje.EstadoAccion, BufferedImage> estadoSprites;

    private float posX;
    private float posY;
    private float vx;
    private float vy;
    private int x;
    private int y;
    private int direccion = RIGHT;

    private static final float MAX_SPEED = 4.5f;
    private static final float ACCELERATION = 0.26f;
    private static final float DECELERATION = 0.28f;

    public SpritePersonaje(Personaje personaje,
                           Map<Personaje.EstadoAccion, BufferedImage> estadoSprites,
                           int x,
                           int y) {

        this.personaje = personaje;
        this.estadoSprites = new EnumMap<>(estadoSprites);

        this.posX = x;
        this.posY = y;
        this.x = x;
        this.y = y;
        this.vx = 0;
        this.vy = 0;
    }

    public Personaje getPersonaje() {
        return personaje;
    }

    public BufferedImage getSprite() {
        BufferedImage resultado = estadoSprites.get(personaje.getEstadoAccion());
        if (resultado == null) {
            resultado = estadoSprites.get(Personaje.EstadoAccion.NORMAL);
        }
        return resultado;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getDireccion() {
        return direccion;
    }

    public void setDireccion(int direccion) {
        this.direccion = direccion;
    }

    public Rectangle getCollisionBox() {
        return new Rectangle(x, y, 64, 64);
    }

    public Rectangle getAttackBox(int range) {
        Rectangle body = getCollisionBox();
        switch (direccion) {
            case LEFT:
                return new Rectangle(body.x - range, body.y, body.width + range, body.height);
            case UP:
                return new Rectangle(body.x, body.y - range, body.width, body.height + range);
            case DOWN:
                return new Rectangle(body.x, body.y, body.width, body.height + range);
            case RIGHT:
            default:
                return new Rectangle(body.x, body.y, body.width + range, body.height);
        }
    }

    public void updateMovement(float dirX, float dirY) {
        float targetX = 0f;
        float targetY = 0f;
        if (dirX != 0f || dirY != 0f) {
            float length = (float) Math.sqrt(dirX * dirX + dirY * dirY);
            targetX = (dirX / length) * MAX_SPEED;
            targetY = (dirY / length) * MAX_SPEED;
        }

        vx = ajustarVelocidad(vx, targetX);
        vy = ajustarVelocidad(vy, targetY);

        posX += vx;
        posY += vy;

        x = Math.round(posX);
        y = Math.round(posY);

        if (Math.abs(vx) > Math.abs(vy)) {
            if (Math.abs(vx) > 0.1f) {
                direccion = vx > 0 ? RIGHT : LEFT;
            }
        } else {
            if (Math.abs(vy) > 0.1f) {
                direccion = vy > 0 ? DOWN : UP;
            }
        }
    }

    private float ajustarVelocidad(float actual, float objetivo) {
        if (actual == objetivo) {
            return actual;
        }
        float diferencia = objetivo - actual;
        float paso = (Math.abs(objetivo) < Math.abs(actual) || objetivo == 0f) ? DECELERATION : ACCELERATION;
        if (Math.abs(diferencia) <= paso) {
            return objetivo;
        }
        return actual + Math.signum(diferencia) * paso;
    }

    public void mover(int dx, int dy) {
        if (dx < 0) {
            direccion = LEFT;
        } else if (dx > 0) {
            direccion = RIGHT;
        } else if (dy < 0) {
            direccion = UP;
        } else if (dy > 0) {
            direccion = DOWN;
        }
        x += dx;
        y += dy;
        posX = x;
        posY = y;
    }
}