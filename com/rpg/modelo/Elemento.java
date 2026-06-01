package modelo;

public class Elemento {
    protected String nombre;
    public int valor;


    public Elemento(String nombre, int valor) {
        this.nombre = nombre;
        this.valor = valor;
    }

    public void setNombre (String nombre) {
        this.nombre = nombre;
    }
    
    public void setValor(int valor) {
        this.valor = valor;
    }
    
    public String getNombre() {
        return nombre;
    }

    public int getValor() {
        return valor;
    }

}
