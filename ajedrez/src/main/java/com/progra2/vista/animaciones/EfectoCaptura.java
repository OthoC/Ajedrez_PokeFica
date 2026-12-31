package com.progra2.vista.animaciones;

import com.progra2.modelo.piezas.*;
import java.awt.*;
import java.awt.Color;

public final class EfectoCaptura {
    private static Color tono(Pieza pieza) {
        if (pieza instanceof Peon) return new Color(0xffd631);
        if (pieza instanceof Caballo) return new Color(0xff742d);
        if (pieza instanceof Alfil) return new Color(0x8d64ff);
        if (pieza instanceof Torre) return new Color(0x31dec9);
        if (pieza instanceof Reina) return new Color(0xff72be);
        return new Color(0x89bfff);
    }

    public static void pintar(Graphics2D g,Pieza pieza,long ms,int x,int y,int tx,int ty,int lado) {
        if (ms<300 || ms>=710 || lado<=0) return;
        Graphics2D p=(Graphics2D)g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        Color color=tono(pieza);
        // El proyectil llega al comenzar la reacción de la víctima.
        if (ms<410) {
            double avance=(ms-300)/110.0;
            for (int i=5;i>=0;i--) {
                double paso=Math.max(0,avance-i*0.055);
                int cx=x+(int)((tx-x)*paso), cy=y+(int)((ty-y)*paso);
                int radio=Math.max(2,lado*(9-i)/75);
                p.setColor(i==0?Color.WHITE:color);
                p.fillOval(cx-radio,cy-radio,radio*2,radio*2);
            }
        } else {
            double t=(ms-410)/300.0;
            p.translate(tx,ty);
            p.setComposite(AlphaComposite.SrcOver.derive((float)(1-t*t)));
            int radio=(int)(lado*(0.12+0.59*t));
            p.setColor(color);
            p.setStroke(new BasicStroke((float)(1+lado*0.075*(1-t))));
            p.drawOval(-radio,-radio,radio*2,radio*2);
            p.setStroke(new BasicStroke(2));
            p.setColor(Color.WHITE);
            p.drawOval(-radio,-radio,radio*2,radio*2);
            if (t<0.3) {
                int r=(int)(lado*0.22*(1-t/0.3));
                p.fillOval(-r,-r,r*2,r*2);
            }
            // Chispas de distintas longitudes que se alejan del impacto.
            for (int i=0;i<14;i++) {
                p.rotate(Math.PI/7);
                int d=(int)(lado*(0.2+t*(0.45+i%3*0.22)));
                int largo=(int)(lado*(1-t)*0.25);
                p.setColor(i%2==0?color:Color.WHITE);
                p.fillPolygon(new int[]{d,d+4,d+largo,d+4},new int[]{0,-3,0,3},4);
            }
        }
        p.dispose();
    }
}
