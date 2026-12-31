package com.progra2.vista.pantallas;

import com.progra2.vista.animaciones.Sprite;
import java.awt.*;
import javax.swing.*;

// Ilustración del inicio. Las coordenadas siguen el lienzo de 500 px del HTML.
final class Portada extends JComponent {
    private final Timer reloj=new Timer(40,e->repaint());

    Portada() {
        addHierarchyListener(e->{
            if (isShowing()) reloj.start();
            else reloj.stop();
        });
    }

    protected void paintComponent(Graphics g) {
        Graphics2D p=(Graphics2D)g.create();
        double escala=Math.min(getWidth()/500.0,getHeight()/410.0);
        p.translate((getWidth()-500*escala)/2,(getHeight()-410*escala)/2);
        p.scale(escala,escala);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        p.setFont(new Font("Segoe UI Black",Font.PLAIN,88));
        p.setPaint(new GradientPaint(58,0,new Color(0x91f7bb),442,0,new Color(0x3addd2)));
        centrar(p,"PokeFica",88);
        p.setFont(new Font("Segoe UI",Font.BOLD,13));
        p.setColor(new Color(0xb4d9db));
        centrar(p,"A J E D R E Z    ·    A R E N A   L O C A L",119);
        p.translate(0,136);
        tablero(p);
        double ms=System.nanoTime()/1000000.0;
        for (int i=0;i<32;i++) {
            int x=(i*73+7)%500, y=(int)((i*37+ms*0.009)%120);
            int brillo=(int)(135+100*Math.sin(ms/450+i));
            p.setColor(new Color(240,244,206,brillo));
            p.fillRect(x-3,y,7,1);
            p.fillRect(x,y-3,1,7);
        }
        personaje(p,Sprite.MEWTWO,250,96,185,ms);
        personaje(p,Sprite.PIKACHU,128,145,113,ms);
        personaje(p,Sprite.MEW,372,133,125,ms);
        p.dispose();
    }

    private void centrar(Graphics2D p,String texto,int y) {
        p.drawString(texto,(500-p.getFontMetrics().stringWidth(texto))/2,y);
    }

    private void tablero(Graphics2D p) {
        p.setColor(new Color(0x204954));
        p.fillPolygon(new int[]{18,250,482,482,250,18},new int[]{166,254,166,175,263,175},6);
        Color clara=new Color(0x89d8c2), oscura=new Color(0x337174);
        for (int fila=0;fila<8;fila++) {
            for (int columna=0;columna<8;columna++) {
                int x=250+(columna-fila)*29;
                int y=78+(columna+fila)*11;
                p.setColor((fila+columna)%2==0?clara:oscura);
                p.fillPolygon(new int[]{x,x+29,x,x-29},new int[]{y,y+11,y+22,y+11},4);
            }
        }
    }

    private void personaje(Graphics2D p,Sprite sprite,int x,int y,int lado,double ms) {
        if (!sprite.disponible()) return;
        int radio=(int)(lado*0.42);
        p.setColor(new Color(6,18,34,128));
        p.fillOval(x-radio,y+(int)(lado*0.275),radio*2,radio/2);
        sprite.pintar(p,"Idle",ms/1300+x/154.0,0,x,y,lado);
    }
}
