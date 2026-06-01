package modelo;

public class Guerrero extends Personaje {
    private int fuerza;

    public Guerrero(String nombre, int nivel, int hp, int fuerza, Arma arma, Elemento objeto, int estado ) {
        super(nombre, nivel, hp, estado, objeto, arma);
        this.fuerza = fuerza;
    }

    public int getFuerza() {
        return this.fuerza;
    }

    public void setFuerza(int fuerza) {
        this.fuerza = fuerza;
    }

    @Override
    public void realizarAccion() {
        System.out.println("El guerrero realiza un ataque físico");
    }

    public void mostrarDotacion() {
        System.out.println("objeto del guerrero: " + this.objeto.getNombre() + " con valor " + this.objeto.getValor());
    }

    public void mostrarArma() {
        System.out.println("Arma del guerrero: " + this.arma.getNombre() + " con daño " + this.arma.getDaño());
    }
}
