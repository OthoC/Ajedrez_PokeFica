package com.progra2.vista.tablero;

import com.progra2.modelo.piezas.Pieza;
import com.progra2.vista.animaciones.Sprite;
import com.progra2.vista.animaciones.EfectoCaptura;

import com.progra2.modelo.*;
import java.awt.*;
import javax.swing.*;

public final class TableroAnimado extends JPanel {
    private final Timer pulso=new Timer(24,e->avanzar());
    private Tablero tablero;
    private int seleccion=-1;
    private long salto;
    private record Viaje(Movimiento m,Pieza atacante,Pieza victima,int casilla,long inicio,Runnable fin) {
        int duracion() { return victima==null ? 440 : 710; }
    }
    private Viaje viaje;
    private static long ahora() { return System.nanoTime()/1000000; }

    public TableroAnimado() {
        super(new GridLayout(8,8));
        addHierarchyListener(e->{ if (isShowing()) pulso.start(); else pulso.stop(); });
    }
    public void actualizar(Tablero t,int origen) {
        tablero=t;
        if (origen!=seleccion) salto=ahora();
        seleccion=origen;
    }
    public void cancelar() { viaje=null; }
    public boolean ocupado() { return viaje!=null; }

    public void iniciar(Movimiento m,Pieza atacante,Pieza victima,int casilla,Runnable fin) {
        viaje=new Viaje(m,atacante,victima,casilla,ahora(),fin);
    }
    public boolean ocultar(int i) { return viaje!=null && i==viaje.m.hasta(); }

    private void avanzar() {
        if (viaje!=null && ahora()-viaje.inicio>=viaje.duracion()) {
            Runnable fin=viaje.fin;
            viaje=null;
            fin.run();
        }
        if (tablero!=null) repaint();
    }

    @Override protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        if (tablero==null) return;
        Graphics2D g=(Graphics2D)graphics.create();
        int lado=getWidth()/8;
        long ms=ahora();
        for (int i=0;i<64;i++) {
            Pieza p=tablero.pieza(i);
            Sprite sprite=Sprite.de(p);
            if (sprite==null || ocultar(i)) continue;
            boolean celebra=viaje==null && tablero.ganador()==p.color;
            boolean saltando=i==seleccion && ms-salto<480;
            String accion=celebra?"Pose":saltando?"Hop":"Idle";
            double ciclo=saltando?(ms-salto)/480.0:ms/(celebra?620.0:1300.0)+i*.137;
            int x=i%8*lado, y=i/8*lado;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(p.esBlanca()?new java.awt.Color(241,255,249,190):new java.awt.Color(19,15,40,180));
            g.fillOval(x+lado/5,y+lado*3/4,lado*3/5,lado/5);
            sprite.pintar(g,accion,ciclo,celebra?0:p.esBlanca()?4:0,
                    x+lado/2,y+lado/2,lado*91/100);
        }
        if (viaje!=null) pintarViaje(g,lado,ms-viaje.inicio);
        g.dispose();
    }

    private void pintarViaje(Graphics2D g,int lado,long ms) {
        int a=viaje.m.desde(), b=viaje.m.hasta(), c=viaje.casilla;
        int dx=b%8-a%8, dy=b/8-a/8;
        boolean ataque=viaje.victima!=null;
        double avance=Math.min(1,ms/(double)viaje.duracion());
        if (ataque) avance=ms<300?ms/600.0:ms<570?.5:.5+.5*Math.min(1,(ms-570)/140.);
        int x=(int)((a%8+.5+dx*avance)*lado), y=(int)((a/8+.5+dy*avance)*lado);
        if (ataque && ms<650) {
            Graphics2D copia=(Graphics2D)g.create();
            copia.setComposite(AlphaComposite.SrcOver.derive((float)Math.min(1,(650-ms)/210.)));
            int vx=c%8*lado, vy=c/8*lado;
            Pieza p=viaje.victima;
            Sprite victima=Sprite.de(p);
            if (victima!=null) {
                victima.pintar(copia,ms<410?"Idle":"Hurt",Math.max(0,ms-410)/250.,
                        p.esBlanca()?4:0,vx+lado/2,vy+lado/2,lado*91/100);
            } else {
                copia.translate(vx,vy);
                new Ficha(viaje.victima).paintIcon(getComponent(c),copia,0,0);
            }
            copia.dispose();
        }
        Sprite atacante=Sprite.de(viaje.atacante);
        if (atacante!=null) {
            int fila=dy==0?(dx>0?6:2):dy<0?4+Integer.signum(dx):Math.floorMod(-Integer.signum(dx),8);
            boolean golpe=ataque && ms>=300 && ms<570;
            atacante.pintar(g,golpe?"Attack":"Walk",golpe?(ms-300)/270.:ms/440.,fila,x,y,lado*91/100);
        } else {
            Graphics2D copia=(Graphics2D)g.create();
            copia.translate(x-lado/2,y-lado/2);
            new Ficha(viaje.atacante).paintIcon(getComponent(a),copia,0,0);
            copia.dispose();
        }
        if (ataque) {
            // En la captura al paso el peón desaparece fuera del destino.
            EfectoCaptura.pintar(g,viaje.atacante,ms,x,y,c%8*lado+lado/2,c/8*lado+lado/2,lado);
        }
    }
}
