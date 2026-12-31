package com.progra2.modelo;

public enum EstadoPartida {
    JUGANDO("Selecciona una pieza"), JAQUE("¡Jaque!"), MATE("Jaque mate."),
    AHOGADO("Tablas por ahogado"), MATERIAL("Tablas por material insuficiente"),
    REPETICION("Tablas por triple repetición"), CINCUENTA("Tablas por 50 movimientos"),
    TIEMPO("Tiempo agotado."), EMPATE_TIEMPO("Tablas por tiempo sin material para dar mate");
    final String texto;
    EstadoPartida(String texto) { this.texto = texto; }
}
