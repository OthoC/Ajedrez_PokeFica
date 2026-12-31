package com.progra2.modelo.piezas;

import com.progra2.modelo.Color;

public final class Alfil extends Pieza {
    public Alfil(Color color) { super(color, 'b', 330, "Alakazam"); }
    @Override public boolean ataca(int f, int c) { return Math.abs(f) == Math.abs(c); }
}
