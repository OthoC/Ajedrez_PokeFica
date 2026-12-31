package com.progra2.modelo.piezas;

import com.progra2.modelo.Color;

public final class Rey extends Pieza {
    public Rey(Color color) { super(color, 'k', 0, "Mewtwo"); }
    @Override public boolean ataca(int f, int c) { return Math.max(Math.abs(f), Math.abs(c)) == 1; }
}
