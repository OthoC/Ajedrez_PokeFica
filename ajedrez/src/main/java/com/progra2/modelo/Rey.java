package com.progra2.modelo;

public final class Rey extends Pieza {
    public Rey(Color color) { super(color, 'k', 0, "Mewtwo"); }
    @Override boolean ataca(int f, int c) { return Math.max(Math.abs(f), Math.abs(c)) == 1; }
}
