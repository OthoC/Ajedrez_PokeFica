package com.progra2.modelo;

import com.progra2.modelo.piezas.Torre;

import java.nio.file.*;
import java.util.Arrays;
import static com.progra2.modelo.EstadoPartida.*;

public class ReglasPrueba {
    static void verificar(boolean ok,String caso) {
        if (!ok) throw new AssertionError(caso);
    }

    static int contar(Tablero t,int nivel) {
        if (nivel==1) return t.legales().size();
        int total=0;
        for (Movimiento m:t.legales()) {
            verificar(t.mover(m),"Movimiento generado");
            total+=contar(t,nivel-1);
            verificar(t.deshacer(),"Deshacer");
        }
        return total;
    }

    static void posicion(Tablero t,String piezas,String derechos,int contador) {
        char[] mapa=new char[64];
        Arrays.fill(mapa,'.');
        for (String p:piezas.split(" ")) mapa[Integer.parseInt(p.substring(1))]=p.charAt(0);
        t.iniciar(new String(mapa),Color.BLANCAS,derechos,contador);
    }

    static void jugar(Tablero t,int... ruta) {
        for (int i=0;i<ruta.length;i+=2)
            verificar(t.mover(new Movimiento(ruta[i],ruta[i+1],'-')),"Jugada "+ruta[i]+" "+ruta[i+1]);
    }

    public static void main(String[] args) throws Exception {
        Tablero t=new Tablero();
        verificar(contar(t,1)==20 && contar(t,2)==400 && contar(t,3)==8902,"Conteo inicial");
        posicion(t,"K60 R56 R63 k4","KQ",0);
        verificar(t.legal(60,58) && t.legal(60,62),"Ambos enroques");
        jugar(t,60,58);
        verificar(t.pieza(59) instanceof Torre && t.pieza(56)==null,"Torre en d1");
        t.deshacer();
        jugar(t,63,55,4,12,55,63,12,4);
        verificar(!t.legal(60,62),"Torre movida");
        posicion(t,"K60 R63 k4 r5","K",0);
        verificar(!t.legal(60,62),"Enroque por jaque");
        t.reiniciar();
        jugar(t,52,36,8,16,36,28,11,27);
        jugar(t,28,19);
        verificar(t.pieza(27)==null && t.capturas().size()==1,"Al paso");
        t.deshacer();
        jugar(t,48,40,16,24);
        verificar(!t.legal(28,19),"Al paso caducado");
        posicion(t,"K60 P8 k7","",0);
        for (char tipo:"qrbn".toCharArray()) {
            verificar(t.mover(new Movimiento(8,0,tipo)) && t.pieza(0).codigo==tipo,"Promoción");
            t.deshacer();
        }
        posicion(t,"K60 k4 B20","",0);
        verificar(t.estado()==MATERIAL,"Material insuficiente");
        posicion(t,"K0 k18 q17","",0);
        verificar(t.estado()==AHOGADO,"Ahogado");
        posicion(t,"K60 k4 R56","",99);
        jugar(t,56,57);
        verificar(t.estado()==CINCUENTA,"50 movimientos");
        t.reiniciar();
        for (int i=0;i<2;i++) jugar(t,62,45,6,21,45,62,21,6);
        verificar(t.estado()==REPETICION,"Repetición");
        t.deshacer();
        verificar(!t.estaTerminada(),"Reabrir");
        Partida p=new Partida("Ana","CPU",true,3);
        p.descontar(1000);
        p.jugar(new Movimiento(52,36,'-'));
        Movimiento cpu=Computadora.elegir(new Tablero(p.tablero));
        verificar(p.juegaCPU() && p.jugar(cpu),"Respuesta legal");
        Path archivo=Files.createTempFile("prueba",".properties");
        try {
            p.guardar(archivo);
            Partida reanudada=Partida.cargar(archivo);
            verificar(reanudada.jugar(new Movimiento(62,45,'-')) ||
                    reanudada.jugar(reanudada.tablero.legales().get(0)),"Reanudar partida");
            reanudada.guardar(archivo);
            reanudada=Partida.cargar(archivo);
            verificar(reanudada.juegaCPU() && reanudada.jugar(Computadora.elegir(new Tablero(reanudada.tablero))),
                    "CPU tras cargar");
            p.guardar(archivo);
            Partida copia=Partida.cargar(archivo);
            verificar(copia.tablero.movimientos().equals(p.tablero.movimientos()),"Recuperación");
            copia.deshacer();
            verificar(copia.tablero.movimientos().isEmpty() && copia.restante(Color.BLANCAS)==179000,"Deshacer CPU");
            copia.descontar(179000);
            verificar(copia.tablero.estado()==TIEMPO && copia.tablero.ganador()==Color.NEGRAS,"Reloj");
            copia.guardar(archivo);
            verificar(Partida.cargar(archivo).tablero.estado()==TIEMPO,"Recuperar fin por tiempo");
            Files.writeString(archivo,"");
            copia.registrar(archivo);
            copia.registrar(archivo);
            verificar(Partida.leer(archivo).size()==3,"Victoria única");
            Files.writeString(archivo,"invalido");
            try { Partida.cargar(archivo); throw new AssertionError("Archivo inválido"); }
            catch (java.io.IOException esperado) { }
        } finally { Files.deleteIfExists(archivo); }
        System.out.println("Reglas, CPU, reloj, persistencia y conteo 20/400/8902 correctos.");
    }
}
