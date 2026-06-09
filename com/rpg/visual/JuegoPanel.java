package visual;

import modelo.Personaje;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class JuegoPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private transient ArrayList<SpritePersonaje> personajes = new ArrayList<>();
    private transient SpritePersonaje seleccionado1;
    private transient SpritePersonaje seleccionado2;
    private boolean menuVisible;
    private transient List<String> menuLineas;
    private transient Rectangle ataqueRect;
    private transient int ataqueTicks;
    private transient BufferedImage[] efectoAttackFrames;
    private transient int efectoAttackFrameIndex;
    private transient int efectoAttackFrameDelay;
    private transient int ataqueDirection;
    private transient int ataquePosX;
    private transient int ataquePosY;
    private static final int EFECTO_FRAME_DURATION = 4;
    private static final int EFECTO_SIZE = 96;
    private transient Runnable tickCallback;
    private String mensaje = "";

    public JuegoPanel() {
        // Inicialización de la vista separada del constructor para evitar warnings.
    }

    public void iniciar() {
        setBackground(Color.BLACK);
        Timer timer = new Timer(16, e -> {
            if (tickCallback != null) {
                tickCallback.run();
            }
            if (ataqueTicks > 0) {
                ataqueTicks--;
                efectoAttackFrameDelay--;
                if (efectoAttackFrameDelay <= 0) {
                    efectoAttackFrameDelay = EFECTO_FRAME_DURATION;
                    efectoAttackFrameIndex++;
                }
                if (ataqueTicks == 0) {
                    ataqueRect = null;
                    efectoAttackFrames = null;
                    efectoAttackFrameIndex = 0;
                    efectoAttackFrameDelay = 0;
                }
            }
            repaint();
        });
        timer.start();
    }

    public void setTickCallback(Runnable tickCallback) {
        this.tickCallback = tickCallback;
    }

    public void agregarPersonaje(SpritePersonaje p) {
        personajes.add(p);
    }

    public void setMenuVisible(boolean menuVisible, List<String> menuLineas) {
        this.menuVisible = menuVisible;
        this.menuLineas = menuLineas;
        repaint();
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
        repaint();
    }

    public void setPersonajesSeleccionados(Personaje p1, Personaje p2) {
        seleccionado1 = getSpritePorPersonaje(p1);
        seleccionado2 = getSpritePorPersonaje(p2);
        repaint();
    }

    public List<SpritePersonaje> getPersonajes() {
        return personajes;
    }

    public void setAttackEffect(Rectangle attackRect, BufferedImage[] frames, int direction) {
        this.ataqueRect = attackRect;
        this.efectoAttackFrames = frames;
        this.ataqueDirection = direction;
        this.ataquePosX = attackRect.x + attackRect.width / 2;
        this.ataquePosY = attackRect.y + attackRect.height / 2;
        this.efectoAttackFrameIndex = 0;
        this.efectoAttackFrameDelay = EFECTO_FRAME_DURATION;
        this.ataqueTicks = frames != null ? frames.length * EFECTO_FRAME_DURATION : 0;
        repaint();
    }

    public void clearAttackRect() {
        ataqueRect = null;
        ataqueTicks = 0;
        efectoAttackFrames = null;
        efectoAttackFrameIndex = 0;
        efectoAttackFrameDelay = 0;
        repaint();
    }

    public SpritePersonaje getSpritePorPersonaje(Personaje personaje) {
        for (SpritePersonaje p : personajes) {
            if (p.getPersonaje() == personaje) {
                return p;
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (SpritePersonaje p : personajes) {
            g.drawImage(
                p.getSprite(),
                p.getX(),
                p.getY(),
                64,
                64,
                null
            );

            g.setColor(Color.WHITE);
            g.drawString(p.getPersonaje().getNombre(), p.getX(), p.getY() - 10);
            g.drawString("HP: " + p.getPersonaje().getHp(), p.getX(), p.getY() - 25);
        }

        if (ataqueRect != null && efectoAttackFrames != null && efectoAttackFrames.length > 0) {
            int index = Math.min(efectoAttackFrameIndex, efectoAttackFrames.length - 1);
            BufferedImage efecto = efectoAttackFrames[index];
            if (efecto != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                double angle = 0.0;
                switch (ataqueDirection) {
                    case SpritePersonaje.LEFT:
                        angle = -Math.PI / 2.0;
                        break;
                    case SpritePersonaje.UP:
                        angle = 0.0;
                        break;
                    case SpritePersonaje.DOWN:
                        angle = Math.PI;
                        break;
                    case SpritePersonaje.RIGHT:
                    default:
                        angle = Math.PI / 2.0;
                        break;
                }
                g2.translate(ataquePosX, ataquePosY);
                g2.rotate(angle);
                g2.drawImage(efecto, -EFECTO_SIZE / 2, -EFECTO_SIZE / 2, EFECTO_SIZE, EFECTO_SIZE, null);
                g2.dispose();
            }
        }

        g.setColor(Color.WHITE);
        g.drawString(mensaje, 20, getHeight() - 20);

        // INFO PANELS EN LAS ESQUINAS
        // Panel Jugador 1 - Esquina superior izquierda
        if (seleccionado1 != null) {
            Personaje p = seleccionado1.getPersonaje();
            int panelWidth = 220;
            int panelHeight = 110;
            int x = 10;
            int y = 10;
            
            g.setColor(new Color(50, 50, 50, 220));
            g.fillRect(x, y, panelWidth, panelHeight);
            g.setColor(new Color(100, 150, 200));
            g.drawRect(x, y, panelWidth, panelHeight);
            
            g.setColor(Color.WHITE);
            g.drawString("JUGADOR 1", x + 10, y + 20);
            g.drawString("Nombre: " + p.getNombre(), x + 10, y + 40);
            g.drawString("HP: " + p.getHp() + "/" + p.getMaxHp(), x + 10, y + 60);
            g.drawString("Nivel: " + p.getNivel(), x + 10, y + 80);
        }

        // Panel Jugador 2 - Esquina superior derecha
        if (seleccionado2 != null) {
            Personaje p = seleccionado2.getPersonaje();
            int panelWidth = 220;
            int panelHeight = 110;
            int x = getWidth() - panelWidth - 10;
            int y = 10;
            
            g.setColor(new Color(50, 50, 50, 220));
            g.fillRect(x, y, panelWidth, panelHeight);
            g.setColor(new Color(200, 100, 100));
            g.drawRect(x, y, panelWidth, panelHeight);
            
            g.setColor(Color.WHITE);
            g.drawString("JUGADOR 2", x + 10, y + 20);
            g.drawString("Nombre: " + p.getNombre(), x + 10, y + 40);
            g.drawString("HP: " + p.getHp() + "/" + p.getMaxHp(), x + 10, y + 60);
            g.drawString("Nivel: " + p.getNivel(), x + 10, y + 80);
        }

        // DEBUG: Dibujar cajas de colisión (COMENTADO)
        /*
        if (ataqueRect != null) {
            g.setColor(new Color(255, 0, 0, 150));
            g.drawRect(ataqueRect.x, ataqueRect.y, ataqueRect.width, ataqueRect.height);
            g.fillRect(ataqueRect.x, ataqueRect.y, ataqueRect.width, ataqueRect.height);
        }
        if (seleccionado1 != null) {
            g.setColor(new Color(255, 255, 0, 100));
            Rectangle box = new Rectangle(seleccionado1.getX(), seleccionado1.getY(), 64, 64);
            g.drawRect(box.x, box.y, box.width, box.height);
        }
        if (seleccionado2 != null) {
            g.setColor(new Color(0, 255, 255, 100));
            Rectangle box = new Rectangle(seleccionado2.getX(), seleccionado2.getY(), 64, 64);
            g.drawRect(box.x, box.y, box.width, box.height);
        }
        */

        if (menuVisible && menuLineas != null) {
            int menuWidth = 360;
            int menuHeight = 20 + 18 * menuLineas.size();
            int x = 20;
            int y = 20;
            g.setColor(new Color(0, 0, 0, 200));
            g.fillRect(x, y, menuWidth, menuHeight);
            g.setColor(Color.WHITE);
            int offset = 18;
            for (String linea : menuLineas) {
                g.drawString(linea, x + 10, y + offset);
                offset += 18;
            }
        }
    }
}