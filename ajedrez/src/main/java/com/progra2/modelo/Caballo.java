package com.progra2.modelo;

public final class Caballo extends Pieza {
    public Caballo(Color color) { super(color, 'n', 320, "Rapidash"); }
    @Override boolean ataca(int f, int c) { return Math.abs(f*c) == 2; }
}
