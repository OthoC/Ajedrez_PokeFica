package com.progra2.modelo.piezas;

import com.progra2.modelo.Color;

public final class Peon extends Pieza {
    public Peon(Color color) { super(color, 'p', 100, "Pikachu"); }
    @Override public boolean ataca(int f, int c) { return f == color.paso() && Math.abs(c) == 1; }
}
