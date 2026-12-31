package com.progra2.modelo;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class Partida {
    public final Tablero tablero = new Tablero();
    public final String blancas, negras;
    public final boolean cpu;
    private final UUID id;
    private final long inicio;
    private final long[] tiempo = new long[2];
    private final List<long[]> anteriores = new ArrayList<>();

    public Partida(String blancas, String negras, boolean cpu, int minutos) {
        this(blancas, negras, cpu, minutos*60000L, UUID.randomUUID());
    }

    private Partida(String b, String n, boolean cpu, long inicio, UUID id) {
        blancas = b.strip();
        negras = n.strip();
        if (blancas.isEmpty() || negras.isEmpty() || blancas.equalsIgnoreCase(negras)
                || inicio<0 || inicio>3600000) throw new IllegalArgumentException("Revisa los nombres y el tiempo");
        this.cpu=cpu;
        this.id=id;
        this.inicio=inicio;
        Arrays.fill(tiempo,inicio);
    }

    public String nombre(Color color) { return color==Color.BLANCAS ? blancas : negras; }
    public boolean juegaCPU() { return cpu && !tablero.esTurnoBlancas() && !tablero.estaTerminada(); }
    public long restante(Color c) { return tiempo[c.ordinal()]; }
    public void descontar(long ms) {
        if (inicio==0 || tablero.estaTerminada()) return;
        int i=tablero.turno().ordinal();
        tiempo[i]=Math.max(0,tiempo[i]-Math.max(ms,0));
        if (tiempo[i]==0) tablero.agotarTiempo();
    }
    public boolean jugar(Movimiento m) {
        if (!tablero.mover(m)) return false;
        anteriores.add(tiempo.clone());
        return true;
    }
    public void deshacer() {
        do {
            if (!tablero.deshacer()) break;
            System.arraycopy(anteriores.remove(anteriores.size()-1),0,tiempo,0,2);
        } while (juegaCPU());
    }
    public Partida nueva() { return new Partida(blancas,negras,cpu,inicio,UUID.randomUUID()); }

    public void guardar(Path ruta) throws IOException {
        Properties datos=new Properties();
        datos.setProperty("id",id.toString());
        datos.setProperty("blancas",blancas);
        datos.setProperty("negras",negras);
        datos.setProperty("cpu",String.valueOf(cpu));
        datos.setProperty("inicio",String.valueOf(inicio));
        datos.setProperty("reloj",tiempo[0]+" "+tiempo[1]);
        List<Movimiento> jugadas=tablero.movimientos();
        datos.setProperty("total",String.valueOf(jugadas.size()));
        for (int i=0;i<jugadas.size();i++) {
            Movimiento m=jugadas.get(i);
            long[] t=anteriores.get(i);
            datos.setProperty("m"+i,m.desde()+" "+m.hasta()+" "+m.promocion()+" "+t[0]+" "+t[1]);
        }
        escribir(datos,ruta);
    }

    private void leerTiempo(String b,String n,boolean fin) {
        long[] valores={Long.parseLong(b),Long.parseLong(n)};
        for (int i=0;i<2;i++) {
            long v=valores[i];
            if (v<0 || v>tiempo[i] || (v!=tiempo[i] && (tablero.turno().ordinal()!=i || tablero.estaTerminada()))
                    || (inicio>0 && !fin && v==0)) throw new IllegalArgumentException();
            tiempo[i]=v;
        }
    }

    public static Partida cargar(Path ruta) throws IOException {
        try {
            Properties d=leer(ruta);
            String cpu=d.getProperty("cpu");
            if (!"true".equals(cpu) && !"false".equals(cpu)) throw new IllegalArgumentException();
            Partida p=new Partida(d.getProperty("blancas"),d.getProperty("negras"),Boolean.parseBoolean(cpu),
                    Long.parseLong(d.getProperty("inicio")),UUID.fromString(d.getProperty("id")));
            int total=Integer.parseInt(d.getProperty("total"));
            if (total<0 || total>20000) throw new IllegalArgumentException();
            for (int i=0;i<total;i++) {
                String[] m=d.getProperty("m"+i).split(" ");
                p.leerTiempo(m[3],m[4],false);
                if (!p.jugar(new Movimiento(Integer.parseInt(m[0]),Integer.parseInt(m[1]),m[2].charAt(0))))
                    throw new IllegalArgumentException();
            }
            String[] reloj=d.getProperty("reloj").split(" ");
            p.leerTiempo(reloj[0],reloj[1],true);
            p.descontar(0);
            return p;
        } catch (RuntimeException error) {
            throw new IOException("Archivo de partida inválido",error);
        }
    }

    public static Properties leer(Path ruta) throws IOException {
        Properties datos=new Properties();
        if (Files.exists(ruta)) try (InputStream in=Files.newInputStream(ruta)) { datos.load(in); }
        return datos;
    }
    private static void escribir(Properties datos,Path ruta) throws IOException {
        Path temporal=Files.createTempFile(ruta.toAbsolutePath().getParent(),"partida",".tmp");
        try {
            try (OutputStream out=Files.newOutputStream(temporal)) { datos.store(out,"PokeFica"); }
            Files.move(temporal,ruta,StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temporal); }
    }
    public void registrar(Path ruta) throws IOException {
        Properties d=leer(ruta);
        d.setProperty("jugador."+blancas,"");
        d.setProperty("jugador."+negras,"");
        String clave="victoria."+id;
        if (tablero.ganador()!=null) d.setProperty(clave,nombre(tablero.ganador()));
        else d.remove(clave);
        escribir(d,ruta);
    }
}
