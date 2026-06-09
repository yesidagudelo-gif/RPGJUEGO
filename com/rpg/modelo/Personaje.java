package modelo;

public class Personaje {
    public enum EstadoAccion {
        NORMAL,
        ATK,
        LOW,
        LOW_ATK,
        DEAD
    }

    protected String nombre;
    private int nivel;
    protected int hp;
    protected int maxHp;
    protected int estado;
    protected Elemento objeto;
    protected Arma arma;
    private EstadoAccion estadoAccion = EstadoAccion.NORMAL;

    public Personaje(String nombre, int nivel, int hp, int estado, Elemento objeto, Arma arma) {
        this.nombre = nombre;
        this.nivel = nivel;
        this.hp = hp;
        this.maxHp = hp;
        this.estado = estado;
        this.objeto = objeto;
        this.arma = arma;
    }

    public String getNombre() {
        return this.nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getNivel() {
        return this.nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }

    public int getHp() {
        return this.hp;
    }

    public int getMaxHp() {
        return this.maxHp;
    }

    public void setHp(int hp) {
        this.hp = hp;
        if (this.hp <= 0) {
            this.hp = 0;
            this.estado = 0;
            this.estadoAccion = EstadoAccion.DEAD;
        } else if (this.hp < this.maxHp / 2) {
            if (this.estadoAccion == EstadoAccion.ATK || this.estadoAccion == EstadoAccion.LOW_ATK) {
                this.estadoAccion = EstadoAccion.LOW_ATK;
            } else {
                this.estadoAccion = EstadoAccion.LOW;
            }
        } else {
            if (this.estadoAccion == EstadoAccion.ATK || this.estadoAccion == EstadoAccion.LOW_ATK) {
                // keep ATK state until explicitly reset
            } else {
                this.estadoAccion = EstadoAccion.NORMAL;
            }
        }
    }

    public EstadoAccion getEstadoAccion() {
        return this.estadoAccion;
    }

    public void setEstadoAccion(EstadoAccion estadoAccion) {
        if (this.hp <= 0) {
            this.estadoAccion = EstadoAccion.DEAD;
        } else {
            this.estadoAccion = estadoAccion;
        }
    }

    public void actualizarEstadoBase() {
        if (this.hp <= 0) {
            this.estadoAccion = EstadoAccion.DEAD;
            return;
        }
        if (this.hp < this.maxHp / 2) {
            this.estadoAccion = EstadoAccion.LOW;
        } else {
            this.estadoAccion = EstadoAccion.NORMAL;
        }
    }

    public int getEstado() {
        return this.estado;
    }

    public void setEstado(int estado) {
        if (estado == 0 || estado == 1) {
            this.estado = estado;
        }
    }

    public Elemento getObjeto() {
        return this.objeto;
    }

        public void setObjeto(Elemento objeto) {
        this.objeto = objeto;
    }

    public Arma getArma() {
        return this.arma;
    }

    public void setArma(Arma arma) {
        this.arma = arma;
    }

    public void realizarAccion() {
        System.out.println("El personaje realiza una acción básica");
    }

    public void atacar(Personaje objetivo) {
        // Calcular daño del arma
        int dañoArma = (this.arma != null) ? this.arma.getDaño() : 0;
        
        // Calcular poder del personaje
        int poder = 0;
        if (this instanceof Mago) {
            poder = ((Mago) this).getMagia();
        } else if (this instanceof Guerrero) {
            poder = ((Guerrero) this).getFuerza();
        } else {
            poder = 5; // Daño por defecto para personajes base
        }
        
        int dañoTotal = poder + dañoArma;
        
        // Aplicar daño
        int hpActual = objetivo.getHp();
        objetivo.setHp(hpActual - dañoTotal);
        
        // Mostrar mensaje de ataque
        System.out.println("\n[ATAQUE] " + this.nombre + " ataca a " + objetivo.getNombre() + "!");
        System.out.println("[DAÑO] Daño causado: " + dañoTotal);
        System.out.println("[HP] HP de " + objetivo.getNombre() + ": " + hpActual + " -> " + objetivo.getHp());
        
        // Verificar si el objetivo muere
        if (objetivo.getHp() <= 0) {
            objetivo.setEstado(0);
            System.out.println(objetivo.getNombre() + " ha sido derrotado!");
        }
    }
}