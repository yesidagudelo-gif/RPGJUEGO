import modelo.Arma;
import modelo.Elemento;
import modelo.Guerrero;
import modelo.Mago;
import modelo.Paladin;
import modelo.Personaje;
import visual.JuegoPanel;
import visual.SpritePersonaje;
import visual.VentanaJuego;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class main {
    public static void main(String[] args) {
        new Game().start();
    }
}

class Game {
    private Personaje heroe;
    private Mago mago;
    private Guerrero guerrero;
    private Paladin paladin;

    private Personaje personaje1;
    private Personaje personaje2;

    private JuegoPanel panel;
    private boolean menuVisible = false;
    private String mensaje = "Presiona M para abrir/cerrar el menú";

    public void start() {
        crearPersonajes();
        BufferedImage spriteHeroe = cargarSprite("assets/personajes/heroe.png");
        BufferedImage spriteMago = cargarSprite("assets/personajes/mago.png");
        BufferedImage spriteGuerrero = cargarSprite("assets/personajes/guerrero.png");
        BufferedImage spritePaladin = cargarSprite("assets/personajes/paladin.png");

        panel = new JuegoPanel();
        panel.agregarPersonaje(new SpritePersonaje(heroe, spriteHeroe, 100, 100));
        panel.agregarPersonaje(new SpritePersonaje(mago, spriteMago, 300, 100));
        panel.agregarPersonaje(new SpritePersonaje(guerrero, spriteGuerrero, 500, 100));
        panel.agregarPersonaje(new SpritePersonaje(paladin, spritePaladin, 700, 100));

        panel.iniciar();

        VentanaJuego ventana = new VentanaJuego();
        ventana.mostrar(panel);
        panel.setFocusable(true);
        panel.requestFocusInWindow();

        seleccionarPersonajesIniciales();
        actualizarSeleccion();

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_M) {
                    menuVisible = !menuVisible;
                    mostrarMenu();
                    return;
                }

                if (menuVisible) {
                    manejarMenu(e);
                    return;
                }

                manejarControles(e);
            }
        });
    }

    private void crearPersonajes() {
        heroe = new Personaje("Heroe", 1, 100, 1, new Elemento("Poción de Vida", 50), new Arma("Espada Corta de cobre", 10, 15));
        mago = new Mago("Mago Supremo", 5, 80, 10, 1, new Arma("Bastón Mágico", 15, 30), new Elemento("Amuleto de Poder", 25));
        guerrero = new Guerrero("Guerrero Valiente", 4, 120, 10, new Arma("Espada Legendaria", 25, 45), new Elemento("Escudo de Hierro", 20), 1);
        paladin = new Paladin("Paladín Santo", 6, 110, 10, 10, 1, new Arma("Espada del Paladín", 30, 50), new Elemento("Escudo Sagrado", 30));
    }

    private void seleccionarPersonajesIniciales() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Selecciona personaje 1:");
        System.out.println("1 - Heroe");
        System.out.println("2 - Mago");
        System.out.println("3 - Guerrero");
        System.out.println("4 - Paladín");
        int p1 = scanner.nextInt();

        System.out.println("Selecciona personaje 2:");
        int p2 = scanner.nextInt();

        personaje1 = obtenerPersonaje(p1);
        personaje2 = obtenerPersonaje(p2);

        if (personaje1 == null || personaje2 == null || personaje1 == personaje2) {
            System.out.println("Selección inválida. Se utilizarán Heroe y Mago por defecto.");
            personaje1 = heroe;
            personaje2 = mago;
        }

        scanner.close();
    }

    private void actualizarSeleccion() {
        panel.setPersonajesSeleccionados(personaje1, personaje2);
        panel.setMenuVisible(menuVisible, crearLineasMenu());
        mensaje = "J1: WASD + F/G, J2: Flechas + Numpad1/2, M: menú";
        panel.setMensaje(mensaje);
    }

    private void mostrarMenu() {
        panel.setMenuVisible(menuVisible, crearLineasMenu());
        mensaje = menuVisible ? "Menú activado. Presiona 1-4 para J1, 5-8 para J2, 0 para cerrar." : "Menú cerrado.";
        panel.setMensaje(mensaje);
        panel.repaint();
    }

    private List<String> crearLineasMenu() {
        List<String> lineas = new ArrayList<>();
        lineas.add("MENU DE SELECCIÓN");
        lineas.add("J1: 1-Heroe 2-Mago 3-Guerrero 4-Paladín");
        lineas.add("J2: 5-Heroe 6-Mago 7-Guerrero 8-Paladín");
        lineas.add("0 - Cerrar menú");
        lineas.add("Evita seleccionar el mismo personaje para ambos.");
        return lineas;
    }

    private void manejarMenu(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_0:
                menuVisible = false;
                panel.setMenuVisible(false, null);
                mensaje = "Menú cerrado.";
                panel.setMensaje(mensaje);
                break;
            case KeyEvent.VK_1:
            case KeyEvent.VK_2:
            case KeyEvent.VK_3:
            case KeyEvent.VK_4:
                cambiarPersonajeJugador(1, e.getKeyCode() - KeyEvent.VK_1 + 1);
                break;
            case KeyEvent.VK_5:
            case KeyEvent.VK_6:
            case KeyEvent.VK_7:
            case KeyEvent.VK_8:
                cambiarPersonajeJugador(2, e.getKeyCode() - KeyEvent.VK_5 + 1);
                break;
            default:
                mensaje = "Tecla no válida en el menú.";
                panel.setMensaje(mensaje);
        }

        panel.repaint();
    }

    private void cambiarPersonajeJugador(int jugador, int opcion) {
        Personaje nuevo = obtenerPersonaje(opcion);
        if (nuevo == null) {
            mensaje = "Selección inválida.";
            panel.setMensaje(mensaje);
            return;
        }

        if (jugador == 1) {
            if (nuevo == personaje2) {
                mensaje = "No puedes seleccionar el mismo personaje para ambos.";
            } else {
                personaje1 = nuevo;
                mensaje = "Jugador 1 ahora es " + personaje1.getNombre();
            }
        } else {
            if (nuevo == personaje1) {
                mensaje = "No puedes seleccionar el mismo personaje para ambos.";
            } else {
                personaje2 = nuevo;
                mensaje = "Jugador 2 ahora es " + personaje2.getNombre();
            }
        }
        panel.setPersonajesSeleccionados(personaje1, personaje2);
        panel.setMensaje(mensaje);
        if (!menuVisible) {
            menuVisible = true;
            panel.setMenuVisible(true, crearLineasMenu());
        }
    }

    private void manejarControles(KeyEvent e) {
        SpritePersonaje sprite1 = panel.getSpritePorPersonaje(personaje1);
        SpritePersonaje sprite2 = panel.getSpritePorPersonaje(personaje2);

        switch (e.getKeyCode()) {
            case KeyEvent.VK_W: moverSprite(sprite1, 0, -5); break;
            case KeyEvent.VK_S: moverSprite(sprite1, 0, 5); break;
            case KeyEvent.VK_A: moverSprite(sprite1, -5, 0); break;
            case KeyEvent.VK_D: moverSprite(sprite1, 5, 0); break;
            case KeyEvent.VK_F: atacar(personaje1, personaje2, false); break;
            case KeyEvent.VK_G: atacar(personaje1, personaje2, true); break;
            case KeyEvent.VK_UP: moverSprite(sprite2, 0, -5); break;
            case KeyEvent.VK_DOWN: moverSprite(sprite2, 0, 5); break;
            case KeyEvent.VK_LEFT: moverSprite(sprite2, -5, 0); break;
            case KeyEvent.VK_RIGHT: moverSprite(sprite2, 5, 0); break;
            case KeyEvent.VK_NUMPAD1: atacar(personaje2, personaje1, false); break;
            case KeyEvent.VK_NUMPAD2: atacar(personaje2, personaje1, true); break;
            default:
                return;
        }

        panel.repaint();
    }

    private void moverSprite(SpritePersonaje sprite, int dx, int dy) {
        if (sprite != null) {
            sprite.mover(dx, dy);
        }
    }

    private void atacar(Personaje atacante, Personaje objetivo, boolean especial) {
        if (objetivo == null || atacante == null) {
            return;
        }
        if (objetivo.getHp() <= 0) {
            mensaje = objetivo.getNombre() + " ya está derrotado.";
            panel.setMensaje(mensaje);
            return;
        }
        int daño = calcularDaño(atacante);
        if (especial) {
            daño += 5;
        }
        int hpAntes = objetivo.getHp();
        objetivo.setHp(Math.max(0, hpAntes - daño));
        mensaje = atacante.getNombre() + (especial ? " usa ataque fuerte " : " ataca ") + objetivo.getNombre() + " y causa " + daño + " puntos.";
        if (objetivo.getHp() <= 0) {
            objetivo.setEstado(0);
            mensaje += " " + objetivo.getNombre() + " ha sido derrotado.";
        }
        panel.setMensaje(mensaje);
    }

    private int calcularDaño(Personaje atacante) {
        int dañoArma = atacante.getArma() != null ? atacante.getArma().getDaño() : 0;
        if (atacante instanceof Mago) {
            return dañoArma + ((Mago) atacante).getMagia();
        }
        if (atacante instanceof Guerrero) {
            return dañoArma + ((Guerrero) atacante).getFuerza();
        }
        return dañoArma + 5;
    }

    private Personaje obtenerPersonaje(int opcion) {
        switch (opcion) {
            case 1: return heroe;
            case 2: return mago;
            case 3: return guerrero;
            case 4: return paladin;
            default: return null;
        }
    }

    private BufferedImage cargarSprite(String ruta) {
        try {
            File archivo = new File(ruta);
            if (!archivo.exists()) {
                System.err.println("No se encontró la imagen: " + ruta);
                BufferedImage imagen = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = imagen.createGraphics();
                g.setColor(Color.GRAY);
                g.fillRect(0, 0, 64, 64);
                g.setColor(Color.WHITE);
                g.drawString("IMG", 10, 32);
                g.dispose();
                return imagen;
            }
            return ImageIO.read(archivo);
        } catch (Exception e) {
            System.err.println("Error al cargar sprite: " + e.getMessage());
            BufferedImage imagen = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = imagen.createGraphics();
            g.setColor(Color.GRAY);
            g.fillRect(0, 0, 64, 64);
            g.setColor(Color.WHITE);
            g.drawString("IMG", 10, 32);
            g.dispose();
            return imagen;
        }
    }
}
