package com.progra2.modelo;

import com.progra2.modelo.piezas.Alfil;
import com.progra2.modelo.piezas.Caballo;
import com.progra2.modelo.piezas.Peon;
import com.progra2.modelo.piezas.Pieza;
import com.progra2.modelo.piezas.Rey;
import com.progra2.modelo.piezas.Torre;

import java.util.*;
import static com.progra2.modelo.Color.*;
import static com.progra2.modelo.EstadoPartida.*;

public class Tablero {
    // Las piezas son inmutables. Cada jugada conserva la posición anterior.
    private record Posicion(Pieza[] piezas, Color turno, String derechos, int paso, int contador) {}
    private record Entrada(Posicion previa, Movimiento jugada, Pieza captura, String clave) {}
    private final List<Entrada> historial = new ArrayList<>();
    private Posicion actual;
    private EstadoPartida estado;
    private String inicial;

    public Tablero() { reiniciar(); }
    public Tablero(Tablero otro) {
        actual = otro.actual;
        historial.addAll(otro.historial);
        inicial = otro.inicial;
        estado = otro.estado;
    }

    public void reiniciar() {
        iniciar("rnbqkbnrpppppppp" + ".".repeat(32) + "PPPPPPPPRNBQKBNR", BLANCAS, "KQkq", 0);
    }

    void iniciar(String mapa, Color turno, String derechos, int contador) {
        Pieza[] piezas = new Pieza[64];
        for (int i=0; i<64; i++) {
            char c = mapa.charAt(i);
            if (c != '.') piezas[i] = Pieza.crear(Character.toLowerCase(c),
                    Character.isUpperCase(c) ? BLANCAS : NEGRAS);
        }
        actual = new Posicion(piezas, turno, derechos, -1, contador);
        historial.clear();
        inicial = clave();
        revisar();
    }

    public Pieza pieza(int i) { return actual.piezas[i]; }
    public Pieza getPieza(int f, int c) { return pieza(8*f+c); }
    public Color turno() { return actual.turno; }
    public boolean esTurnoBlancas() { return turno() == BLANCAS; }
    public EstadoPartida estado() { return estado; }
    public boolean estaTerminada() { return estado != JUGANDO && estado != JAQUE; }
    public Color ganador() { return estado == MATE || estado == TIEMPO ? turno().opuesto() : null; }
    public String getMensaje() {
        return estado.texto + (ganador() == null ? "" :
                " Ganan las " + (ganador() == BLANCAS ? "blancas." : "negras."));
    }
    public List<Movimiento> movimientos() { return historial.stream().map(Entrada::jugada).toList(); }
    public List<Pieza> capturas() {
        return historial.stream().map(Entrada::captura).filter(Objects::nonNull).toList();
    }

    private static boolean ataca(Pieza[] piezas, int origen, int destino) {
        Pieza p = piezas[origen];
        int f = destino/8 - origen/8, c = destino%8 - origen%8;
        if (origen == destino || !p.ataca(f,c)) return false;
        if (p instanceof Caballo) return true;
        int salto = 8*Integer.signum(f) + Integer.signum(c);
        for (int i=origen+salto; i!=destino; i+=salto)
            if (piezas[i] != null) return false;
        return true;
    }

    private static boolean amenazada(Pieza[] piezas, int i, Color atacante) {
        for (int j=0; j<64; j++)
            if (piezas[j] != null && piezas[j].color == atacante && ataca(piezas,j,i)) return true;
        return false;
    }

    private static boolean jaque(Pieza[] piezas, Color color) {
        for (int i=0; i<64; i++)
            if (piezas[i] instanceof Rey && piezas[i].color == color)
                return amenazada(piezas,i,color.opuesto());
        throw new IllegalStateException("Falta el rey");
    }
    public boolean estaEnJaque(boolean blancas) { return jaque(actual.piezas, blancas ? BLANCAS : NEGRAS); }

    private static String derecho(int esquina) {
        return switch (esquina) {
            case 0 -> "q";
            case 7 -> "k";
            case 56 -> "Q";
            case 63 -> "K";
            default -> "";
        };
    }

    private boolean enroque(int a, int b) {
        if (a != (esTurnoBlancas() ? 60 : 4) || Math.abs(a-b) != 2) return false;
        int paso = b>a ? 1 : -1, torre = b>a ? a+3 : a-4;
        if (!actual.derechos.contains(derecho(torre)) || !(pieza(torre) instanceof Torre)
                || pieza(torre).color != turno()) return false;
        for (int i=a+paso; i!=torre; i+=paso) if (pieza(i) != null) return false;
        return !jaque(actual.piezas,turno()) && !amenazada(actual.piezas,a+paso,turno().opuesto());
    }

    private boolean desplazamiento(int a, int b) {
        Pieza p = pieza(a);
        if (p instanceof Peon) {
            int paso = turno().paso()*8;
            if (a%8 != b%8) return ataca(actual.piezas,a,b) && (pieza(b)!=null || b==actual.paso);
            return pieza(b)==null && (b==a+paso || (a/8==(esTurnoBlancas()?6:1)
                    && b==a+2*paso && pieza(a+paso)==null));
        }
        return ataca(actual.piezas,a,b) || (p instanceof Rey && enroque(a,b));
    }

    public boolean promociona(int a, int b) {
        return pieza(a) instanceof Peon && (b/8==0 || b/8==7);
    }

    private int casillaCaptura(int a, int b) {
        return pieza(a) instanceof Peon && b==actual.paso ? b-8*turno().paso() : b;
    }

    // La misma simulación valida y ejecuta, incluida la retirada del peón al paso.
    private Pieza[] simular(Movimiento m) {
        int a=m.desde(), b=m.hasta();
        if (a<0 || a>=64 || b<0 || b>=64 || pieza(a)==null || pieza(a).color!=turno()
                || pieza(b) instanceof Rey || (pieza(b)!=null && pieza(b).color==turno())) return null;
        if (!desplazamiento(a,b)) return null;
        if (promociona(a,b) ? "qrbn".indexOf(m.promocion())<0 : m.promocion()!='-') return null;
        Pieza[] copia = actual.piezas.clone();
        copia[casillaCaptura(a,b)] = null;
        copia[a] = null;
        copia[b] = promociona(a,b) ? Pieza.crear(m.promocion(),turno()) : pieza(a);
        if (pieza(a) instanceof Rey && Math.abs(a-b)==2) {
            int torre = b>a ? a+3 : a-4;
            copia[(a+b)/2] = pieza(torre);
            copia[torre] = null;
        }
        return jaque(copia,turno()) ? null : copia;
    }

    private static boolean dentro(int f, int c) { return f>=0 && f<8 && c>=0 && c<8; }
    public boolean puedeMover(int f,int c,int nf,int nc) {
        return dentro(f,c) && dentro(nf,nc) && legal(f*8+c,nf*8+nc);
    }
    public boolean legal(int a,int b) {
        return !estaTerminada() && simular(new Movimiento(a,b,promociona(a,b)?'q':'-'))!=null;
    }
    public List<Movimiento> legales() {
        List<Movimiento> lista = new ArrayList<>();
        for (int a=0; a<64; a++) if (pieza(a)!=null && pieza(a).color==turno())
            for (int b=0; b<64; b++) if (legal(a,b))
                for (char c : (promociona(a,b)?"qrbn":"-").toCharArray())
                    lista.add(new Movimiento(a,b,c));
        return lista;
    }
    public boolean mover(int f,int c,int nf,int nc) {
        if (!puedeMover(f,c,nf,nc)) return false;
        int a=f*8+c, b=nf*8+nc;
        return mover(new Movimiento(a,b,promociona(a,b)?'q':'-'));
    }

    public boolean mover(Movimiento m) {
        if (estaTerminada()) return false;
        Pieza[] copia = simular(m);
        if (copia==null) return false;
        int a=m.desde(), b=m.hasta();
        Pieza captura = pieza(casillaCaptura(a,b));
        String derechos = actual.derechos.replace(derecho(a),"").replace(derecho(b),"");
        if (pieza(a) instanceof Rey) derechos = derechos.replaceAll(esTurnoBlancas()?"[KQ]":"[kq]","");
        boolean peon = pieza(a) instanceof Peon;
        Posicion previa = actual;
        actual = new Posicion(copia,turno().opuesto(),derechos,peon && Math.abs(a-b)==16 ? (a+b)/2 : -1,
                peon || captura!=null ? 0 : actual.contador+1);
        historial.add(new Entrada(previa,m,captura,clave()));
        revisar();
        return true;
    }

    public boolean deshacer() {
        if (historial.isEmpty()) return false;
        actual = historial.remove(historial.size()-1).previa;
        revisar();
        return true;
    }

    private String clave() {
        StringBuilder s = new StringBuilder();
        for (Pieza p : actual.piezas)
            s.append(p==null ? '.' : p.esBlanca()?Character.toUpperCase(p.codigo):p.codigo);
        s.append(turno()).append(actual.derechos);
        // El derecho al paso sólo distingue posiciones si la captura es legal.
        if (actual.paso>=0) for (int i=0;i<64;i++)
            if (pieza(i) instanceof Peon && simular(new Movimiento(i,actual.paso,'-'))!=null) {
                s.append(actual.paso);
                break;
            }
        return s.toString();
    }

    private boolean sinMaterial(Color lado) {
        int caballos=0, alfiles=0, tonos=0;
        boolean ayuda=false;
        for (int i=0;i<64;i++) {
            Pieza p=pieza(i);
            if (p==null || p instanceof Rey) continue;
            if (p instanceof Alfil) tonos |= 1 << ((i/8+i%8)%2);
            if (p.color!=lado) {
                if (!(p instanceof Alfil)) ayuda=true;
            } else if (p instanceof Caballo) caballos++;
            else if (p instanceof Alfil) alfiles++;
            else return false;
        }
        if (caballos>0) return caballos==1 && alfiles==0 && tonos==0 && !ayuda;
        return alfiles==0 || (tonos!=3 && !ayuda);
    }

    public void agotarTiempo() {
        if (!estaTerminada()) estado = sinMaterial(turno().opuesto()) ? EMPATE_TIEMPO : TIEMPO;
    }

    private void revisar() {
        estado = jaque(actual.piezas,turno()) ? JAQUE : JUGANDO;
        boolean hay=false;
        for (int a=0;a<64 && !hay;a++) if (pieza(a)!=null && pieza(a).color==turno())
            for (int b=0;b<64;b++) if (legal(a,b)) { hay=true; break; }
        if (!hay) estado = estado==JAQUE ? MATE : AHOGADO;
        else if (sinMaterial(BLANCAS) && sinMaterial(NEGRAS)) estado=MATERIAL;
        else if (actual.contador>=100) estado=CINCUENTA;
        else if (!historial.isEmpty()) {
            String clave=historial.get(historial.size()-1).clave;
            int veces=inicial.equals(clave)?1:0;
            for (Entrada e:historial) if (e.clave.equals(clave)) veces++;
            if (veces>=3) estado=REPETICION;
        }
    }
}
