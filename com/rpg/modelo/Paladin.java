package modelo;

public class Paladin extends Guerrero {
    private int fe;

    public Paladin(String nombre, int nivel, int hp, int fuerza, int fe, int estado, Arma arma, Elemento objeto) {
        super(nombre, nivel, hp, fuerza, arma, objeto, estado);
        this.fe = fe;
    }

    public int getFe() {
        return this.fe;
    }

    public void setFe(int fe) {
        this.fe = fe;
    }

    @Override
    public void realizarAccion() {
        System.out.println("El paladín utiliza un ataque bendecido por su fe");
    }
}
