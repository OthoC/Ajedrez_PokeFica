package com.progra2.modelo;

public final class Alfil extends Pieza {
    public Alfil(Color color) { super(color, 'b', 330, "Alakazam"); }
    @Override boolean ataca(int f, int c) { return Math.abs(f) == Math.abs(c); }
}
