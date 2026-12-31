package com.progra2.modelo.piezas;

import com.progra2.modelo.Color;

public final class Reina extends Pieza {
    public Reina(Color color) { super(color, 'q', 900, "Mew"); }
    @Override public boolean ataca(int f, int c) { return f == 0 || c == 0 || Math.abs(f) == Math.abs(c); }
}
