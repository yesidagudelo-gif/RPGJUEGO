package modelo;

public class Arma extends Elemento {
    public int daño;

    public Arma(String nombre, int valor, int daño) {
        super(nombre, valor);
        this.daño = daño;
    }

    public int getDaño() {
        return daño;
    }
    
    public void setDaño(int daño) {
        this.daño = daño;
    }

}
