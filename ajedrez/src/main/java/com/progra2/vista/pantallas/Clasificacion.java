package com.progra2.vista.pantallas;

import com.progra2.vista.VentanaAjedrez;

import java.awt.*;
import java.awt.event.KeyEvent;
import javax.swing.*;

public final class Clasificacion extends JPanel {
    private static final Color MENTA=new Color(0x60e4c4), BLANCO=new Color(0xecf6ff),
            GRIS=new Color(0xa7bdcd), ORO=new Color(0xffd578);
    private static final int FILAS=4;
    private final JLabel[] jugadores=new JLabel[FILAS];
    private final JButton volver=boton("Volver al menú",true);
    private final JButton anterior=boton("‹",false), siguiente=boton("›",false);
    private String[] nombres;
    private int[] victorias, puestos;
    private int inicio;

    public Clasificacion(VentanaAjedrez ventana) {
        setLayout(null);
        for(int i=0;i<FILAS;i++) {
            jugadores[i]=new JLabel();
            jugadores[i].setFont(fuente(16,true));
            jugadores[i].setForeground(BLANCO);
            jugadores[i].putClientProperty("html.disable",Boolean.TRUE);
            add(jugadores[i]);
        }
        anterior.getAccessibleContext().setAccessibleName("Página anterior");
        siguiente.getAccessibleContext().setAccessibleName("Página siguiente");
        anterior.addActionListener(e->pagina(inicio-FILAS));
        siguiente.addActionListener(e->pagina(inicio+FILAS));
        volver.addActionListener(e->ventana.menu());
        registerKeyboardAction(e->ventana.menu(),KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),
                WHEN_IN_FOCUSED_WINDOW);
    }

    public void mostrar(String[] nombres,int[] victorias) {
        this.nombres=nombres;
        this.victorias=victorias;
        puestos=new int[nombres.length];
        // Ordenamos ambos arreglos juntos. Los empates mantienen el orden alfabético.
        for(int i=1;i<nombres.length;i++) {
            String nombre=nombres[i];
            int total=victorias[i], j=i;
            while(j>0 && victorias[j-1]<total) {
                nombres[j]=nombres[j-1];
                victorias[j]=victorias[j-1];
                j--;
            }
            nombres[j]=nombre;
            victorias[j]=total;
        }
        for(int i=0;i<nombres.length;i++) {
            puestos[i]=i>0 && victorias[i]==victorias[i-1]?puestos[i-1]:i+1;
        }
        pagina(0);
    }

    private void pagina(int desde) {
        inicio=desde;
        anterior.setVisible(nombres.length>FILAS);
        siguiente.setVisible(nombres.length>FILAS);
        anterior.setEnabled(inicio>0);
        siguiente.setEnabled(inicio+FILAS<nombres.length);
        for(int i=0;i<FILAS;i++) {
            int n=inicio+i;
            JLabel l=jugadores[i];
            l.setText(n<nombres.length?nombres[n]:"");
            l.setToolTipText(n<nombres.length?nombres[n]+" · "+victorias[n]+" victorias":null);
            l.getAccessibleContext().setAccessibleName(l.getToolTipText());
        }
        repaint();
    }

    public void doLayout() {
        int x=getWidth()/2-235,y=getHeight()/2-250;
        for(int i=0;i<FILAS;i++) jugadores[i].setBounds(x+98,y+146+i*57,248,49);
        anterior.setBounds(x+144,y+383,34,32);
        siguiente.setBounds(x+292,y+383,34,32);
        volver.setBounds(x+28,y+432,414,43);
    }

    private static Font fuente(int tam,boolean fuerte) {
        return new Font("Segoe UI",fuerte?Font.BOLD:Font.PLAIN,tam);
    }
    private static Graphics2D pincel(Graphics g) {
        Graphics2D p=(Graphics2D)g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return p;
    }
    private static void centrar(Graphics2D p,String texto,int x,int y) {
        p.drawString(texto,x-p.getFontMetrics().stringWidth(texto)/2,y);
    }
    private JButton boton(String texto,boolean principal) {
        JButton b=new JButton(texto) {
            protected void paintComponent(Graphics g) {
                Graphics2D p=pincel(g);
                int w=getWidth(),h=getHeight();
                p.setColor(new Color(isEnabled()?0x294754:0x1b3141));
                if(principal) p.setPaint(new GradientPaint(0,0,MENTA,w,0,new Color(0x24c29d)));
                p.fillRoundRect(1,1,w-2,h-2,16,16);
                if(hasFocus() || getModel().isRollover()) {
                    p.setColor(BLANCO);
                    p.drawRoundRect(1,1,w-3,h-3,16,16);
                }
                if(getModel().isPressed()) p.translate(0,1);
                p.setColor(principal?new Color(0x103435):isEnabled()?MENTA:GRIS.darker());
                p.setFont(fuente(principal?15:23,true));
                centrar(p,texto,w/2,h/2+(principal?5:7));
                p.dispose();
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(b);
        return b;
    }

    private void copa(Graphics2D p) {
        p.setColor(new Color(0x30413f));
        p.fillOval(29,27,58,58);
        p.setColor(ORO);
        p.setStroke(new BasicStroke(2.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        p.drawRoundRect(40,45,36,13,10,10);
        p.fillRoundRect(46,41,24,6,4,4);
        p.fillArc(47,35,22,28,180,180);
        p.fillRect(47,45,22,6);
        p.drawLine(58,60,58,69);
        p.drawLine(50,70,66,70);
        p.setStroke(new BasicStroke(1));
    }

    protected void paintComponent(Graphics g) {
        Graphics2D p=pincel(g);
        MenuInicio.fondo(p,getWidth(),getHeight());
        p.translate(getWidth()/2-235,getHeight()/2-250);
        p.setColor(new Color(0,0,0,50));
        p.fillRoundRect(-4,6,478,504,32,32);
        p.setPaint(new GradientPaint(0,0,new Color(0x1c3241),400,500,new Color(0x152534)));
        p.fillRoundRect(0,0,470,500,30,30);
        p.setColor(new Color(0x365867));
        p.drawRoundRect(0,0,470,500,30,30);
        copa(p);
        p.setColor(MENTA);
        p.setFont(fuente(12,true));
        p.drawString("POKEFICA   /   CLASIFICACIÓN",104,43);
        p.setColor(BLANCO);
        p.setFont(fuente(26,true));
        p.drawString("Victorias por jugador",103,75);
        p.setColor(new Color(0x314c59));
        p.drawLine(28,103,442,103);
        if(nombres!=null && nombres.length>0) {
            p.setColor(GRIS);
            p.setFont(fuente(11,true));
            centrar(p,"PUESTO",62,133);
            p.drawString("JUGADOR",98,133);
            centrar(p,"VICTORIAS",391,133);
            for(int i=0;i<FILAS && inicio+i<nombres.length;i++) {
                fila(p,inicio+i,146+57*i);
            }
            p.setFont(fuente(13,false));
            p.setColor(GRIS);
            String resumen=nombres.length==1?"1 jugador":nombres.length+" jugadores";
            if(nombres.length>FILAS) resumen="Página "+(inicio/FILAS+1)+" de "+((nombres.length+FILAS-1)/FILAS);
            centrar(p,resumen,235,404);
        } else {
            p.setColor(BLANCO);
            p.setFont(fuente(19,true));
            centrar(p,"Aún no hay jugadores",235,247);
            p.setColor(GRIS);
            p.setFont(fuente(14,false));
            centrar(p,"Juega una partida para empezar la clasificación.",235,278);
        }
        p.dispose();
    }

    private void fila(Graphics2D p,int i,int y) {
        boolean lider=puestos[i]==1 && victorias[i]>0;
        p.setColor(new Color(lider?0x1b4248:0x243848));
        p.fillRoundRect(28,y,414,49,16,16);
        if(lider) {
            p.setColor(new Color(0x397771));
            p.drawRoundRect(28,y,414,49,16,16);
        }
        Color medalla=GRIS;
        if(victorias[i]>0) {
            if(puestos[i]==1) medalla=ORO;
            if(puestos[i]==2) medalla=new Color(0xd1e4f8);
            if(puestos[i]==3) medalla=new Color(0xf3af83);
        }
        p.setColor(new Color(0x152a37));
        p.fillOval(46,y+9,32,32);
        p.setColor(medalla);
        p.drawOval(46,y+9,32,32);
        p.setFont(fuente(puestos[i]>99?11:15,true));
        centrar(p,""+puestos[i],62,y+30);
        p.setColor(lider?MENTA:BLANCO);
        p.setFont(fuente(19,true));
        centrar(p,""+victorias[i],391,y+31);
    }
}
