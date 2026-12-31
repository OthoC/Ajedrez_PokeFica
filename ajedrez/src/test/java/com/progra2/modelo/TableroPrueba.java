package com.progra2.modelo;

import com.progra2.modelo.piezas.Pieza;

// Pruebas sin bibliotecas: ejecutar main. Un fallo detiene la prueba.
public class TableroPrueba {
    private static int comprobaciones = 0;

    private static void comprobar(boolean resultado, String descripcion) {
        if (!resultado) throw new AssertionError(descripcion);
        comprobaciones++;
    }

    public static void main(String[] args) {
        Tablero tablero = new Tablero();
        Pieza[][] antes = new Pieza[8][8];
        for (int f = 0; f < 8; f++) {
            for (int c = 0; c < 8; c++) antes[f][c] = tablero.getPieza(f, c);
        }
        int movimientos = 0;
        for (int f = 0; f < 8; f++) {
            for (int c = 0; c < 8; c++) {
                for (int nf = 0; nf < 8; nf++) {
                    for (int nc = 0; nc < 8; nc++) {
                        if (tablero.puedeMover(f, c, nf, nc)) movimientos++;
                    }
                }
            }
        }
        comprobar(movimientos == 20, "20 movimientos iniciales");
        for (int f = 0; f < 8; f++) {
            for (int c = 0; c < 8; c++) {
                comprobar(antes[f][c] == tablero.getPieza(f, c), "Consultar no cambia el tablero");
            }
        }
        comprobar(!tablero.estaEnJaque(true) && !tablero.estaEnJaque(false), "Inicio sin jaque");
        comprobar(!tablero.mover(1, 0, 2, 0), "Turno incorrecto");
        comprobar(!tablero.mover(7, 0, 5, 0), "Torre bloqueada");
        comprobar(!tablero.puedeMover(-1, 0, 0, 0), "Limites");

        comprobar(tablero.mover(6, 4, 4, 4), "e4");
        comprobar(tablero.mover(1, 3, 3, 3), "d5");
        comprobar(tablero.mover(7, 5, 3, 1), "Bb5 jaque");
        comprobar(tablero.estaEnJaque(false), "Detecta jaque de alfil");
        comprobar(!tablero.estaTerminada(), "Jaque con respuestas no es mate");
        comprobar(!tablero.mover(1, 0, 2, 0), "No puede ignorar el jaque");
        comprobar(!tablero.esTurnoBlancas(), "Rechazo mantiene el turno");
        comprobar(tablero.mover(1, 2, 2, 2), "c6 bloquea jaque");
        comprobar(!tablero.estaEnJaque(false), "Bloqueo resuelve jaque");
        comprobar(tablero.mover(3, 1, 2, 2), "Bxc6 jaque con captura");
        comprobar(tablero.mover(1, 1, 2, 2), "bxc6 captura al atacante");
        comprobar(!tablero.estaEnJaque(false), "Captura resuelve jaque");

        tablero.reiniciar();
        comprobar(tablero.mover(6, 5, 5, 5), "f3");
        comprobar(tablero.mover(1, 4, 3, 4), "e5");
        comprobar(tablero.mover(6, 6, 4, 6), "g4");
        comprobar(tablero.mover(0, 3, 4, 7), "Qh4 mate");
        comprobar(tablero.estaTerminada() && tablero.estaEnJaque(true), "Mate a blancas");
        comprobar(tablero.getMensaje().equals("Jaque mate. Ganan las negras."), "Resultado negras");
        String resultado = tablero.getMensaje();
        comprobar(!tablero.mover(6, 0, 5, 0), "No permite jugar tras el mate");
        comprobar(tablero.getMensaje().equals(resultado), "Conserva resultado");

        tablero.reiniciar();
        comprobar(!tablero.estaTerminada() && tablero.esTurnoBlancas(), "Reinicio tras mate");
        comprobar(tablero.mover(6, 4, 4, 4), "e4");
        comprobar(tablero.mover(1, 4, 3, 4), "e5");
        comprobar(tablero.mover(7, 5, 4, 2), "Bc4");
        comprobar(tablero.mover(0, 1, 2, 2), "Nc6");
        comprobar(tablero.mover(7, 3, 3, 7), "Qh5");
        comprobar(tablero.mover(0, 6, 2, 5), "Nf6");
        comprobar(tablero.mover(3, 7, 1, 5), "Qxf7 mate");
        comprobar(tablero.estaTerminada() && tablero.estaEnJaque(false), "Mate a negras");
        comprobar(tablero.getMensaje().equals("Jaque mate. Ganan las blancas."), "Resultado blancas");
        System.out.println(comprobaciones + " comprobaciones correctas.");
    }
}
