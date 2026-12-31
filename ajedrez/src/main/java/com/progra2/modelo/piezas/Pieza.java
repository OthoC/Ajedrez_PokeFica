package com.progra2.modelo.piezas;

import com.progra2.modelo.Color;

public abstract class Pieza {
    public final Color color;
    public final char codigo;
    public final int valor;
    private final String pokemon;

    protected Pieza(Color color, char codigo, int valor, String pokemon) {
        this.color = color;
        this.codigo = codigo;
        this.valor = valor;
        this.pokemon = pokemon;
    }
    public boolean esBlanca() { return color == Color.BLANCAS; }
    public String getTipo() { return getClass().getSimpleName(); }
    public String getPokemon() { return pokemon; }
    public String icono() { return "" + (char)(0x265A + "kqrbnp".indexOf(codigo)); }

    // Desplazamiento de ataque. El tablero comprueba obstáculos y seguridad del rey.
    public abstract boolean ataca(int filas, int columnas);

    public static Pieza crear(char tipo, Color color) {
        return switch (tipo) {
            case 'p' -> new Peon(color);
            case 'r' -> new Torre(color);
            case 'n' -> new Caballo(color);
            case 'b' -> new Alfil(color);
            case 'q' -> new Reina(color);
            case 'k' -> new Rey(color);
            default -> throw new IllegalArgumentException();
        };
    }
}
