package visual;

import modelo.Personaje;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class JuegoPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private transient ArrayList<SpritePersonaje> personajes = new ArrayList<>();
    private transient SpritePersonaje seleccionado1;
    private transient SpritePersonaje seleccionado2;
    private boolean menuVisible;
    private transient List<String> menuLineas;
    private String mensaje = "";

    public JuegoPanel() {
        // Inicialización de la vista separada del constructor para evitar warnings.
    }

    public void iniciar() {
        setBackground(Color.BLACK);
        Timer timer = new Timer(16, e -> repaint());
        timer.start();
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

        g.setColor(Color.DARK_GRAY);
        g.fillRect(950, 0, 330, getHeight());

        g.setColor(Color.WHITE);
        g.drawString("--- Selección ---", 970, 30);

        if (seleccionado1 != null) {
            Personaje p = seleccionado1.getPersonaje();
            g.drawString("Personaje 1:", 970, 60);
            g.drawString("Nombre: " + p.getNombre(), 970, 80);
            g.drawString("HP: " + p.getHp(), 970, 100);
            g.drawString("Nivel: " + p.getNivel(), 970, 120);
        }

        if (seleccionado2 != null) {
            Personaje p = seleccionado2.getPersonaje();
            g.drawString("Personaje 2:", 970, 160);
            g.drawString("Nombre: " + p.getNombre(), 970, 180);
            g.drawString("HP: " + p.getHp(), 970, 200);
            g.drawString("Nivel: " + p.getNivel(), 970, 220);
        }

        if (seleccionado1 != null) {
            g.setColor(new Color(255, 255, 255, 80));
            g.drawRect(seleccionado1.getX() - 4, seleccionado1.getY() - 4, 72, 72);
        }
        if (seleccionado2 != null) {
            g.setColor(new Color(0, 255, 0, 120));
            g.drawRect(seleccionado2.getX() - 4, seleccionado2.getY() - 4, 72, 72);
        }

        g.setColor(Color.WHITE);
        g.drawString(mensaje, 20, getHeight() - 20);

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