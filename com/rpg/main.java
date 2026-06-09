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
import java.util.Map;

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
    private SpritePersonaje sprite1;
    private SpritePersonaje sprite2;

    private Map<Personaje.EstadoAccion, BufferedImage> spritesHeroe;
    private Map<Personaje.EstadoAccion, BufferedImage> spritesMago;
    private Map<Personaje.EstadoAccion, BufferedImage> spritesGuerrero;
    private Map<Personaje.EstadoAccion, BufferedImage> spritesPaladin;

    private JuegoPanel panel;
    private boolean menuVisible = true;
    private boolean inicialSeleccion = true;
    private String mensaje = "Selecciona P1 con 1-4 y P2 con 5-8. 0 cierra el menú.";
    private int ataqueTicks = 0;
    private SpritePersonaje atacanteActivo;
    private BufferedImage[] meleeVfx;
    private BufferedImage[] magicVfx;

    private boolean p1Up;
    private boolean p1Down;
    private boolean p1Left;
    private boolean p1Right;
    private boolean p2Up;
    private boolean p2Down;
    private boolean p2Left;
    private boolean p2Right;

    public void start() {
        crearPersonajes();
        spritesHeroe = cargarSpritesPersonaje(new Color(160, 160, 160));
        spritesMago = cargarSpritesPersonaje(new Color(50, 130, 220));
        spritesGuerrero = cargarSpritesPersonaje(new Color(200, 40, 40));
        spritesPaladin = cargarSpritesPersonaje(new Color(220, 210, 70));

        meleeVfx = cargarEfectos("assets/VFX/MELEE", 3);
        magicVfx = cargarEfectos("assets/VFX/MAGIC", 2);

        panel = new JuegoPanel();
        panel.setTickCallback(this::tick);

        panel.iniciar();

        VentanaJuego ventana = new VentanaJuego();
        ventana.mostrar(panel);
        panel.setFocusable(true);
        panel.requestFocusInWindow();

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

                manejarTecla(e, true);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (!menuVisible) {
                    manejarTecla(e, false);
                }
            }
        });
    }

    private void crearPersonajes() {
        heroe = new Personaje("Heroe", 1, 100, 1, new Elemento("Poción de Vida", 50), new Arma("Espada Corta de cobre", 10, 15));
        mago = new Mago("Mago Supremo", 5, 80, 10, 1, new Arma("Bastón Mágico", 15, 30), new Elemento("Amuleto de Poder", 25));
        guerrero = new Guerrero("Guerrero Valiente", 4, 120, 10, new Arma("Espada Legendaria", 25, 45), new Elemento("Escudo de Hierro", 20), 1);
        paladin = new Paladin("Paladín Santo", 6, 110, 10, 10, 1, new Arma("Espada del Paladín", 30, 50), new Elemento("Escudo Sagrado", 30));
    }

    private void manejarTecla(KeyEvent e, boolean presionado) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W:
                p1Up = presionado;
                break;
            case KeyEvent.VK_S:
                p1Down = presionado;
                break;
            case KeyEvent.VK_A:
                p1Left = presionado;
                break;
            case KeyEvent.VK_D:
                p1Right = presionado;
                break;
            case KeyEvent.VK_UP:
                p2Up = presionado;
                break;
            case KeyEvent.VK_DOWN:
                p2Down = presionado;
                break;
            case KeyEvent.VK_LEFT:
                p2Left = presionado;
                break;
            case KeyEvent.VK_RIGHT:
                p2Right = presionado;
                break;
            case KeyEvent.VK_F:
                if (presionado) {
                    SpritePersonaje sprite1 = panel.getSpritePorPersonaje(personaje1);
                    realizarAtaque(sprite1, false);
                }
                break;
            case KeyEvent.VK_G:
                if (presionado) {
                    SpritePersonaje sprite1 = panel.getSpritePorPersonaje(personaje1);
                    realizarAtaque(sprite1, true);
                }
                break;
            case KeyEvent.VK_NUMPAD1:
                if (presionado) {
                    SpritePersonaje sprite2 = panel.getSpritePorPersonaje(personaje2);
                    realizarAtaque(sprite2, false);
                }
                break;
            case KeyEvent.VK_NUMPAD2:
                if (presionado) {
                    SpritePersonaje sprite2 = panel.getSpritePorPersonaje(personaje2);
                    realizarAtaque(sprite2, true);
                }
                break;
        }
    }

    private void tick() {
        actualizarMovimiento();
        if (ataqueTicks > 0) {
            ataqueTicks--;
            if (ataqueTicks == 0) {
                if (atacanteActivo != null) {
                    atacanteActivo.getPersonaje().actualizarEstadoBase();
                    atacanteActivo = null;
                }
                panel.clearAttackRect();
            }
        }
    }

    private void actualizarMovimiento() {
        SpritePersonaje sprite1 = panel.getSpritePorPersonaje(personaje1);
        SpritePersonaje sprite2 = panel.getSpritePorPersonaje(personaje2);

        if (sprite1 != null) {
            sprite1.updateMovement(getAxis(p1Left, p1Right), getAxis(p1Up, p1Down));
        }
        if (sprite2 != null) {
            sprite2.updateMovement(getAxis(p2Left, p2Right), getAxis(p2Up, p2Down));
        }
    }

    private float getAxis(boolean negative, boolean positive) {
        if (negative == positive) {
            return 0f;
        }
        return negative ? -1f : 1f;
    }

    private Map<Personaje.EstadoAccion, BufferedImage> cargarSpritesPersonaje(Color color) {
        Map<Personaje.EstadoAccion, BufferedImage> sprites = new java.util.EnumMap<>(Personaje.EstadoAccion.class);
        sprites.put(Personaje.EstadoAccion.NORMAL, recolorSprite(cargarSprite("assets/personajes/PJBASE.png"), color));
        sprites.put(Personaje.EstadoAccion.ATK, recolorSprite(cargarSprite("assets/personajes/PJATK.png"), color));
        sprites.put(Personaje.EstadoAccion.LOW, recolorSprite(cargarSprite("assets/personajes/PJLOW.png"), color));
        sprites.put(Personaje.EstadoAccion.LOW_ATK, recolorSprite(cargarSprite("assets/personajes/PJLOWATK.png"), color));
        sprites.put(Personaje.EstadoAccion.DEAD, recolorSprite(cargarSprite("assets/personajes/PJDEAD.png"), color));
        return sprites;
    }

    private BufferedImage recolorSprite(BufferedImage base, Color tint) {
        BufferedImage resultado = new BufferedImage(base.getWidth(), base.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < base.getWidth(); x++) {
            for (int y = 0; y < base.getHeight(); y++) {
                int pixel = base.getRGB(x, y);
                int alpha = (pixel >> 24) & 0xff;
                if (alpha == 0) {
                    resultado.setRGB(x, y, pixel);
                    continue;
                }
                int red = (pixel >> 16) & 0xff;
                int green = (pixel >> 8) & 0xff;
                int blue = pixel & 0xff;
                int brillo = (red + green + blue) / 3;
                if (brillo < 64) {
                    resultado.setRGB(x, y, new Color(0, 0, 0, alpha).getRGB());
                } else {
                    float factor = brillo / 255f;
                    int nr = Math.min(255, Math.max(0, (int) (tint.getRed() * factor)));
                    int ng = Math.min(255, Math.max(0, (int) (tint.getGreen() * factor)));
                    int nb = Math.min(255, Math.max(0, (int) (tint.getBlue() * factor)));
                    resultado.setRGB(x, y, new Color(nr, ng, nb, alpha).getRGB());
                }
            }
        }
        return resultado;
    }

    private BufferedImage[] cargarEfectos(String basePath, int count) {
        BufferedImage[] frames = new BufferedImage[count];
        for (int i = 0; i < count; i++) {
            frames[i] = cargarSprite(basePath + (i + 1) + ".png");
        }
        return frames;
    }

    private void actualizarSeleccion() {
        panel.setPersonajesSeleccionados(personaje1, personaje2);
        panel.setMenuVisible(menuVisible, crearLineasMenu());
        if (personaje1 == null || personaje2 == null) {
            mensaje = "Selecciona P1 con 1-4 y P2 con 5-8. 0 cierra el menú.";
        } else {
            mensaje = "J1: WASD + F/G, J2: Flechas + Numpad1/2, M: menú";
            if (inicialSeleccion) {
                inicialSeleccion = false;
                menuVisible = false;
                panel.setMenuVisible(false, null);
            }
        }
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
                if (personaje1 == null || personaje2 == null) {
                    mensaje = "Debes seleccionar ambos personajes antes de cerrar el menú.";
                    panel.setMensaje(mensaje);
                } else {
                    menuVisible = false;
                    panel.setMenuVisible(false, null);
                    mensaje = "Menú cerrado.";
                    panel.setMensaje(mensaje);
                }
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
                if (sprite1 != null) {
                    panel.getPersonajes().remove(sprite1);
                }
                Map<Personaje.EstadoAccion, BufferedImage> sprites = obtenerSpritesPersonaje(personaje1);
                sprite1 = new SpritePersonaje(personaje1, sprites, 100, 400);
                panel.agregarPersonaje(sprite1);
                mensaje = "Jugador 1 ahora es " + personaje1.getNombre();
            }
        } else {
            if (nuevo == personaje1) {
                mensaje = "No puedes seleccionar el mismo personaje para ambos.";
            } else {
                personaje2 = nuevo;
                if (sprite2 != null) {
                    panel.getPersonajes().remove(sprite2);
                }
                Map<Personaje.EstadoAccion, BufferedImage> sprites = obtenerSpritesPersonaje(personaje2);
                sprite2 = new SpritePersonaje(personaje2, sprites, 1000, 400);
                panel.agregarPersonaje(sprite2);
                mensaje = "Jugador 2 ahora es " + personaje2.getNombre();
            }
        }
        panel.setPersonajesSeleccionados(personaje1, personaje2);
        actualizarSeleccion();
    }

    private Map<Personaje.EstadoAccion, BufferedImage> obtenerSpritesPersonaje(Personaje p) {
        if (p == heroe) return spritesHeroe;
        if (p == mago) return spritesMago;
        if (p == guerrero) return spritesGuerrero;
        if (p == paladin) return spritesPaladin;
        return spritesHeroe;
    }

    private void manejarControles(KeyEvent e) {
        if (personaje1 == null || personaje2 == null) {
            mensaje = "Selecciona ambos personajes antes de jugar.";
            panel.setMensaje(mensaje);
            return;
        }

        SpritePersonaje sprite1 = panel.getSpritePorPersonaje(personaje1);
        SpritePersonaje sprite2 = panel.getSpritePorPersonaje(personaje2);

        switch (e.getKeyCode()) {
            case KeyEvent.VK_W:
                moverSprite(sprite1, 0, -5);
                break;
            case KeyEvent.VK_S:
                moverSprite(sprite1, 0, 5);
                break;
            case KeyEvent.VK_A:
                moverSprite(sprite1, -5, 0);
                break;
            case KeyEvent.VK_D:
                moverSprite(sprite1, 5, 0);
                break;
            case KeyEvent.VK_F:
                realizarAtaque(sprite1, false);
                break;
            case KeyEvent.VK_G:
                realizarAtaque(sprite1, true);
                break;
            case KeyEvent.VK_UP:
                moverSprite(sprite2, 0, -5);
                break;
            case KeyEvent.VK_DOWN:
                moverSprite(sprite2, 0, 5);
                break;
            case KeyEvent.VK_LEFT:
                moverSprite(sprite2, -5, 0);
                break;
            case KeyEvent.VK_RIGHT:
                moverSprite(sprite2, 5, 0);
                break;
            case KeyEvent.VK_NUMPAD1:
                realizarAtaque(sprite2, false);
                break;
            case KeyEvent.VK_NUMPAD2:
                realizarAtaque(sprite2, true);
                break;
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

    private void realizarAtaque(SpritePersonaje atacante, boolean especial) {
        if (atacante == null || atacante.getPersonaje() == null || atacante.getPersonaje().getHp() <= 0) {
            return;
        }

        boolean bajo = atacante.getPersonaje().getHp() < atacante.getPersonaje().getMaxHp() / 2;
        if (bajo) {
            atacante.getPersonaje().setEstadoAccion(Personaje.EstadoAccion.LOW_ATK);
        } else {
            atacante.getPersonaje().setEstadoAccion(Personaje.EstadoAccion.ATK);
        }

        int rango = especial ? 50 : 40;
        Rectangle ataqueRect = atacante.getAttackBox(rango);
        BufferedImage[] efecto = atacante.getPersonaje() instanceof Mago ? magicVfx : meleeVfx;
        panel.setAttackEffect(ataqueRect, efecto, atacante.getDireccion());
        atacanteActivo = atacante;
        ataqueTicks = efecto != null ? efecto.length * 4 : 12;

        boolean impacto = false;
        for (SpritePersonaje objetivo : panel.getPersonajes()) {
            if (objetivo == atacante) {
                continue;
            }
            if (objetivo.getPersonaje().getHp() <= 0) {
                continue;
            }
            if (ataqueRect.intersects(objetivo.getCollisionBox())) {
                impacto = true;
                int daño = calcularDaño(atacante.getPersonaje());
                if (especial) {
                    daño += 5;
                }
                int hpAntes = objetivo.getPersonaje().getHp();
                objetivo.getPersonaje().setHp(Math.max(0, hpAntes - daño));
                mensaje = atacante.getPersonaje().getNombre() + (especial ? " usa ataque fuerte " : " ataca ") + objetivo.getPersonaje().getNombre() + " y causa " + daño + " puntos.";
                if (objetivo.getPersonaje().getHp() <= 0) {
                    mensaje += " " + objetivo.getPersonaje().getNombre() + " ha sido derrotado.";
                }
                panel.setMensaje(mensaje);
            }
        }

        if (!impacto) {
            mensaje = atacante.getPersonaje().getNombre() + " ataca al aire.";
            panel.setMensaje(mensaje);
        }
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
