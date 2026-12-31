package com.progra2.modelo;

public class Tablero {
    // null significa que la casilla esta vacia.
    private Pieza[][] casillas;
    private boolean turnoBlancas;
    private String mensaje;
    private boolean partidaTerminada;

    public Tablero() {
        reiniciar();
    }

    public void reiniciar() {
        casillas = new Pieza[8][8];
        turnoBlancas = true;
        partidaTerminada = false;
        mensaje = "Selecciona una pieza de las blancas.";
        String[] orden = {"Torre", "Caballo", "Alfil", "Reina",
                          "Rey", "Alfil", "Caballo", "Torre"};
        for (int columna = 0; columna < 8; columna++) {
            casillas[0][columna] = new Pieza(orden[columna], false);
            casillas[1][columna] = new Pieza("Peon", false);
            casillas[6][columna] = new Pieza("Peon", true);
            casillas[7][columna] = new Pieza(orden[columna], true);
        }
    }

    public Pieza getPieza(int fila, int columna) {
        return casillas[fila][columna];
    }

    public boolean esTurnoBlancas() { return turnoBlancas; }
    public String getMensaje() { return mensaje; }
    public boolean estaTerminada() { return partidaTerminada; }

    private boolean dentro(int fila, int columna) {
        return fila >= 0 && fila < 8 && columna >= 0 && columna < 8;
    }

    // Primero comprueba el desplazamiento y luego la seguridad del rey.
    public boolean puedeMover(int fila, int columna, int nuevaFila, int nuevaColumna) {
        if (partidaTerminada) return false;
        if (!dentro(fila, columna) || !dentro(nuevaFila, nuevaColumna)) return false;
        if (fila == nuevaFila && columna == nuevaColumna) return false;
        Pieza pieza = casillas[fila][columna];
        Pieza destino = casillas[nuevaFila][nuevaColumna];
        if (pieza == null || pieza.esBlanca() != turnoBlancas) return false;
        if (destino != null) {
            if (destino.esBlanca() == pieza.esBlanca()) return false;
            // El rey no se captura en ajedrez.
            if (destino.getTipo().equals("Rey")) return false;
        }

        if (!desplazamientoValido(fila, columna, nuevaFila, nuevaColumna)) return false;

        // Prueba el movimiento temporalmente sin cambiar el turno ni el mensaje.
        casillas[nuevaFila][nuevaColumna] = pieza;
        casillas[fila][columna] = null;
        boolean reyEnPeligro = estaEnJaque(pieza.esBlanca());
        // Siempre restaura las dos casillas, incluso cuando habia una captura.
        casillas[fila][columna] = pieza;
        casillas[nuevaFila][nuevaColumna] = destino;
        return !reyEnPeligro;
    }

    private boolean desplazamientoValido(int fila, int columna, int nuevaFila, int nuevaColumna) {
        Pieza pieza = casillas[fila][columna];
        Pieza destino = casillas[nuevaFila][nuevaColumna];

        int distanciaFila = Math.abs(nuevaFila - fila);
        int distanciaColumna = Math.abs(nuevaColumna - columna);
        switch (pieza.getTipo()) {
            case "Peon":
                int direccion = pieza.esBlanca() ? -1 : 1;
                int filaInicial = pieza.esBlanca() ? 6 : 1;
                if (columna == nuevaColumna && destino == null) {
                    if (nuevaFila - fila == direccion) return true;
                    return fila == filaInicial && nuevaFila - fila == 2 * direccion
                            && casillas[fila + direccion][columna] == null;
                }
                return distanciaColumna == 1 && nuevaFila - fila == direccion
                        && destino != null;
            case "Caballo":
                return (distanciaFila == 2 && distanciaColumna == 1)
                        || (distanciaFila == 1 && distanciaColumna == 2);
            case "Rey":
                return distanciaFila <= 1 && distanciaColumna <= 1;
            case "Torre":
                return (fila == nuevaFila || columna == nuevaColumna)
                        && caminoLibre(fila, columna, nuevaFila, nuevaColumna);
            case "Alfil":
                return distanciaFila == distanciaColumna
                        && caminoLibre(fila, columna, nuevaFila, nuevaColumna);
            case "Reina":
                return (fila == nuevaFila || columna == nuevaColumna
                        || distanciaFila == distanciaColumna)
                        && caminoLibre(fila, columna, nuevaFila, nuevaColumna);
            default:
                return false;
        }
    }

    // Amenazar una casilla no es lo mismo que poder mover: los peones
    // amenazan diagonales y los reyes amenazan las casillas vecinas.
    private boolean casillaAmenazada(int fila, int columna, boolean atacanBlancas) {
        for (int f = 0; f < 8; f++) {
            for (int c = 0; c < 8; c++) {
                Pieza pieza = casillas[f][c];
                if (pieza != null && pieza.esBlanca() == atacanBlancas
                        && (f != fila || c != columna)) {
                    if (pieza.getTipo().equals("Peon")) {
                        int direccion = pieza.esBlanca() ? -1 : 1;
                        if (fila - f == direccion && Math.abs(columna - c) == 1) return true;
                    } else if (desplazamientoValido(f, c, fila, columna)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean estaEnJaque(boolean blancas) {
        for (int fila = 0; fila < 8; fila++) {
            for (int columna = 0; columna < 8; columna++) {
                Pieza pieza = casillas[fila][columna];
                if (pieza != null && pieza.esBlanca() == blancas
                        && pieza.getTipo().equals("Rey")) {
                    return casillaAmenazada(fila, columna, !blancas);
                }
            }
        }
        return false;
    }

    private boolean hayMovimientosLegales() {
        // Recorre las piezas del turno y sus posibles destinos con ciclos.
        for (int fila = 0; fila < 8; fila++) {
            for (int columna = 0; columna < 8; columna++) {
                Pieza pieza = casillas[fila][columna];
                if (pieza != null && pieza.esBlanca() == turnoBlancas) {
                    for (int nuevaFila = 0; nuevaFila < 8; nuevaFila++) {
                        for (int nuevaColumna = 0; nuevaColumna < 8; nuevaColumna++) {
                            if (puedeMover(fila, columna, nuevaFila, nuevaColumna)) return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private void revisarFinDeTurno() {
        boolean jaque = estaEnJaque(turnoBlancas);
        if (!hayMovimientosLegales()) {
            partidaTerminada = true;
            if (jaque) {
                mensaje = "Jaque mate. Ganan las " + (turnoBlancas ? "negras." : "blancas.");
            } else {
                mensaje = "Tablas por ahogado: no hay movimientos legales y el rey no esta en jaque.";
            }
        } else if (jaque) {
            mensaje += " Jaque a las " + (turnoBlancas ? "blancas." : "negras.");
        }
    }

    private boolean caminoLibre(int fila, int columna, int nuevaFila, int nuevaColumna) {
        int pasoFila = 0;
        int pasoColumna = 0;
        if (nuevaFila > fila) pasoFila = 1;
        if (nuevaFila < fila) pasoFila = -1;
        if (nuevaColumna > columna) pasoColumna = 1;
        if (nuevaColumna < columna) pasoColumna = -1;
        fila += pasoFila;
        columna += pasoColumna;
        while (fila != nuevaFila || columna != nuevaColumna) {
            if (casillas[fila][columna] != null) return false;
            fila += pasoFila;
            columna += pasoColumna;
        }
        return true;
    }

    public boolean mover(int fila, int columna, int nuevaFila, int nuevaColumna) {
        // Conserva el resultado cuando la partida ya ha terminado.
        if (partidaTerminada) return false;
        if (!puedeMover(fila, columna, nuevaFila, nuevaColumna)) {
            mensaje = "Movimiento no permitido: revisa el destino y la seguridad de tu rey.";
            return false;
        }
        Pieza pieza = casillas[fila][columna];
        Pieza capturada = casillas[nuevaFila][nuevaColumna];
        casillas[nuevaFila][nuevaColumna] = pieza;
        casillas[fila][columna] = null;
        mensaje = pieza.getPokemon() + " se ha movido.";
        if (capturada != null) {
            mensaje = pieza.getPokemon() + " captura a " + capturada.getPokemon() + ".";
        }
        // Para esta primera version, la promocion es siempre a reina.
        if (pieza.getTipo().equals("Peon") && (nuevaFila == 0 || nuevaFila == 7)) {
            casillas[nuevaFila][nuevaColumna] = new Pieza("Reina", pieza.esBlanca());
            mensaje += " Pikachu se convierte en Mew (reina).";
        }
        turnoBlancas = !turnoBlancas;
        revisarFinDeTurno();
        return true;
    }
}
