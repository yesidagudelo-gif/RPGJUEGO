package visual;

import javax.swing.*;

public class VentanaJuego extends JFrame {

    private static final long serialVersionUID = 1L;

    public VentanaJuego() {
        super("RPG");
    }

    public void mostrar(JuegoPanel panel) {
        setSize(1280, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        add(panel);
        setVisible(true);
    }
}