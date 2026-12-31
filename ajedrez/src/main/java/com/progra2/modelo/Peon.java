package com.progra2.modelo;

public final class Peon extends Pieza {
    public Peon(Color color) { super(color, 'p', 100, "Pikachu"); }
    @Override boolean ataca(int f, int c) { return f == color.paso() && Math.abs(c) == 1; }
}
