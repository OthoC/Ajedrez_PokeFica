package com.progra2.controlador;

import com.progra2.modelo.piezas.Peon;
import com.progra2.modelo.piezas.Pieza;

import com.progra2.modelo.*;
import com.progra2.vista.VentanaAjedrez;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import javax.swing.SwingWorker;

public final class Controlador {
    private final VentanaAjedrez vista;
    private final Path carpeta=Path.of(System.getProperty("pokefica.datos",
            Path.of(System.getProperty("user.home"),".pokefica").toString()));
    private final Path registro=carpeta.resolve("jugadores.properties");
    private final Path archivo=carpeta.resolve("partida.properties");
    private Partida partida;
    private int origen=-1;
    private long ultimo;
    private SwingWorker<Movimiento,Void> motor;
    private boolean pausa;

    public Controlador(VentanaAjedrez vista) {
        this.vista=vista;
        javax.swing.Timer reloj=new javax.swing.Timer(100,e->tic());
        vista.addHierarchyListener(e->{
            if (vista.isShowing()) reloj.start();
            else reloj.stop();
        });
    }

    private void tic() {
        if (pausa || vista.animando() || partida==null || partida.tablero.estaTerminada()) return;
        long ahora=System.nanoTime()/1000000;
        partida.descontar(ahora-ultimo);
        ultimo=ahora;
        if (partida.tablero.estaTerminada()) finalizar();
        else vista.relojes(partida);
    }

    private void cancelar() {
        vista.cancelarAnimacion();
        if (motor!=null) motor.cancel(true);
        motor=null;
        origen=-1;
    }

    private void registrar() {
        try {
            Files.createDirectories(carpeta);
            partida.registrar(registro);
        } catch (IOException | IllegalArgumentException e) { vista.aviso("Error de registro. "+e.getMessage()); }
    }

    private void abrir(Partida p) {
        cancelar();
        partida=p;
        pausa=true;
        registrar();
        vista.dibujar(p,origen);
        ultimo=System.nanoTime()/1000000;
        pausa=false;
        if (p.tablero.estaTerminada()) {
            vista.resultado(p);
            return;
        }
        computadora();
    }

    public void nueva(String b,String n,boolean cpu,int minutos) {
        try { abrir(new Partida(b,cpu?"CPU":n,cpu,minutos)); }
        catch (IllegalArgumentException e) { vista.aviso("Usa dos nombres distintos y no vacíos."); }
    }

    public void menu() {
        if (!partida.tablero.estaTerminada() && !vista.confirmar("¿Volver al menú? Se perderán los cambios sin guardar.")) return;
        cancelar();
        partida=null;
        vista.menu();
    }
    public void reiniciar() {
        if (vista.confirmar("¿Empezar otra partida con los mismos jugadores?")) abrir(partida.nueva());
    }
    public void revancha() {
        if (partida!=null && partida.tablero.estaTerminada()) abrir(partida.nueva());
    }
    public void guardar() {
        tic();
        if (Files.exists(archivo) && !vista.confirmar("¿Reemplazar la partida guardada?")) return;
        try {
            Files.createDirectories(carpeta);
            partida.guardar(archivo);
            vista.aviso("Partida guardada en "+archivo);
        } catch (IOException e) { vista.aviso("No se pudo guardar. "+e.getMessage()); }
    }
    public void cargar() {
        if (!Files.exists(archivo)) { vista.aviso("Todavía no hay una partida guardada."); return; }
        try { abrir(Partida.cargar(archivo)); }
        catch (IOException e) { vista.aviso(e.getMessage()); }
    }
    public void estadisticas() {
        try {
            Properties d=Partida.leer(registro);
            Map<String,Integer> puntos=new TreeMap<>();
            for (String clave:d.stringPropertyNames()) {
                if (clave.startsWith("jugador.")) puntos.putIfAbsent(clave.substring(8),0);
                if (clave.startsWith("victoria.")) puntos.merge(d.getProperty(clave),1,Integer::sum);
            }
            vista.clasificacion(puntos);
        } catch (IOException | IllegalArgumentException e) { vista.aviso(e.getMessage()); }
    }
    public void deshacer() {
        if (partida.tablero.movimientos().isEmpty()) return;
        cancelar();
        partida.deshacer();
        abrir(partida);
    }
    public void pulsar(int i) {
        if (vista.animando()) return;
        tic();
        Tablero t=partida.tablero;
        if (t.estaTerminada() || partida.juegaCPU()) return;
        if (origen==i) origen=-1;
        else if (t.pieza(i)!=null && t.pieza(i).color==t.turno()) origen=i;
        else if (origen>=0 && t.legal(origen,i)) {
            char tipo=t.promociona(origen,i)?vista.promocion():'-';
            tic();
            if (tipo!=' ' && !t.estaTerminada()) jugar(new Movimiento(origen,i,tipo));
            return;
        }
        vista.dibujar(partida,origen);
    }

    private void jugar(Movimiento m) {
        Tablero t=partida.tablero;
        Pieza pieza=t.pieza(m.desde());
        int destino=m.hasta();
        if (pieza instanceof Peon && t.pieza(destino)==null && m.desde()%8!=destino%8)
            destino-=8*t.turno().paso();
        Pieza capturada=t.pieza(destino);
        if (!partida.jugar(m)) return;
        origen=-1;
        vista.sonido(capturada!=null?2:1);
        if (vista.animar(m,pieza,capturada,destino,this::continuar)) vista.dibujar(partida,-1);
        else continuar();
    }

    private void continuar() {
        ultimo=System.nanoTime()/1000000;
        if (partida.tablero.estaTerminada()) { finalizar(); return; }
        vista.dibujar(partida,origen);
        computadora();
    }
    private void finalizar() {
        cancelar();
        registrar();
        vista.dibujar(partida,-1);
        vista.sonido(3);
        vista.resultado(partida);
    }
    private void computadora() {
        if (!partida.juegaCPU()) return;
        Tablero copia=new Tablero(partida.tablero);
        motor=new SwingWorker<>() {
            protected Movimiento doInBackground() { return Computadora.elegir(copia); }
            protected void done() {
                if (motor!=this || isCancelled()) return;
                motor=null;
                tic();
                if (!partida.juegaCPU()) return;
                try { jugar(get()); }
                catch (Exception e) { vista.aviso("Error de la computadora. "+e.getMessage()); }
            }
        };
        motor.execute();
    }
}
