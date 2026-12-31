package com.progra2.modelo.piezas;

import com.progra2.modelo.Color;

public final class Torre extends Pieza {
    public Torre(Color color) { super(color, 'r', 500, "Snorlax"); }
    @Override public boolean ataca(int f, int c) { return f == 0 || c == 0; }
}
