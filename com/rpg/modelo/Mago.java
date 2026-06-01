package modelo;

public class Mago extends Personaje {
    private int magia;

    public Mago(String nombre, int nivel, int hp, int magia , int estado, Arma arma, Elemento objeto) {
        super(nombre, nivel, hp, estado , objeto, arma);
        this.magia = magia;
    }

    public int getMagia() {
        return this.magia;
    }

    public void setMagia(int magia) {
        this.magia = magia;
    }

    @Override
    public void realizarAccion() {
        System.out.println("El mago lanza un hechizo místico");
    }
}