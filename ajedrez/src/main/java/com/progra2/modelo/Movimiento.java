package com.progra2.modelo;

public record Movimiento(int desde, int hasta, char promocion) {
    public static String nombre(int i) { return "" + (char)('a'+i%8) + (8-i/8); }
    public String toString() {
        return nombre(desde) + nombre(hasta) + (promocion == '-' ? "" : promocion);
    }
}
