package com.progra2.modelo;

import com.progra2.modelo.piezas.Peon;
import com.progra2.modelo.piezas.Pieza;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public final class Computadora {
    // Evalúa cada jugada y la captura más valiosa disponible en la respuesta.
    public static Movimiento elegir(Tablero t) {
        Movimiento mejor=null;
        int max=Integer.MIN_VALUE;
        for (Movimiento m:t.legales()) {
            if (Thread.currentThread().isInterrupted()) return null;
            int puntos=valor(t,m);
            t.mover(m);
            if (t.estado()==EstadoPartida.MATE) puntos=100000;
            else if (t.estaTerminada()) puntos=0;
            else {
                int respuesta=0;
                for (Movimiento r:t.legales()) respuesta=Math.max(respuesta,valor(t,r));
                puntos-=respuesta;
                if (t.estado()==EstadoPartida.JAQUE) puntos+=30;
                int i=m.hasta();
                puntos+=14-Math.abs(7-2*(i%8))-Math.abs(7-2*(i/8));
            }
            t.deshacer();
            puntos+=ThreadLocalRandom.current().nextInt(6);
            if (puntos>max) { max=puntos; mejor=m; }
        }
        return mejor;
    }

    private static int valor(Tablero t,Movimiento m) {
        Pieza p=t.pieza(m.hasta());
        int valor=p==null ? 0 : p.valor;
        if (p==null && t.pieza(m.desde()) instanceof Peon && m.desde()%8!=m.hasta()%8) valor=100;
        if (m.promocion()!='-') valor+=Pieza.crear(m.promocion(),t.turno()).valor-100;
        return valor;
    }
}
