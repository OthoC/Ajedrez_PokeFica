package com.progra2.modelo;

public final class Torre extends Pieza {
    public Torre(Color color) { super(color, 'r', 500, "Snorlax"); }
    @Override boolean ataca(int f, int c) { return f == 0 || c == 0; }
}
