package com.progra2.modelo;

public enum Color {
    BLANCAS, NEGRAS;
    public Color opuesto() { return this == BLANCAS ? NEGRAS : BLANCAS; }
    public int paso() { return this == BLANCAS ? -1 : 1; }
}
