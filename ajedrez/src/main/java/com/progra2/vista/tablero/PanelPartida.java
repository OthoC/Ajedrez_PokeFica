package com.progra2.vista.tablero;

import com.progra2.modelo.piezas.Pieza;
import com.progra2.vista.animaciones.Sprite;

import com.progra2.controlador.Controlador;
import com.progra2.modelo.*;
import com.progra2.modelo.Color;
import java.awt.*;
import javax.swing.*;

public final class PanelPartida extends JPanel {
    private static final java.awt.Color MENTA=new java.awt.Color(0x61e5c5),
            TEXTO=new java.awt.Color(0xeaf6fb), SUAVE=new java.awt.Color(0xa2bfca);
    private final JCheckBox audio=new JCheckBox("Sonido",true);
    private final JLabel turno=texto(15), aviso=texto(12);
    private final JLabel[] nombres={texto(14),texto(14)}, relojes={texto(17),texto(17)};
    private final JLabel[] bajas={texto(13),texto(13)};
    private final JButton[] botones=new JButton[4];
    private final Historial historial=new Historial();
    private final JScrollPane scroll=new JScrollPane(historial);
    private int activo;

    public PanelPartida(Controlador control) {
        setLayout(null);
        setOpaque(false);
        setPreferredSize(new Dimension(284,0));
        turno.setForeground(MENTA);
        aviso.setForeground(MENTA);
        for (JLabel l:bajas) {
            l.setForeground(SUAVE);
            l.setFont(new Font("Segoe UI Symbol",Font.PLAIN,13));
        }
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new java.awt.Color(0x1d3241));
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(30);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8,0));
        add(scroll);
        botones[0]=boton("Deshacer","↶");
        botones[1]=boton("Guardar","▣");
        botones[2]=boton("Reiniciar","↻");
        botones[3]=boton("Menú","☰");
        botones[0].addActionListener(e->control.deshacer());
        botones[1].addActionListener(e->control.guardar());
        botones[2].addActionListener(e->control.reiniciar());
        botones[3].addActionListener(e->control.menu());
        audio.setOpaque(false);
        audio.setForeground(TEXTO);
        audio.setFont(fuente(13,false));
        audio.setIcon(new Marca());
        audio.setSelectedIcon(audio.getIcon());
        audio.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(audio);
    }

    private static Font fuente(int tam,boolean fuerte) {
        return new Font("Segoe UI",fuerte?Font.BOLD:Font.PLAIN,tam);
    }
    private JLabel texto(int tam) {
        JLabel l=new JLabel();
        l.setForeground(TEXTO);
        l.setFont(fuente(tam,true));
        add(l);
        return l;
    }

    public boolean sonidoActivo() { return audio.isSelected(); }

    public void doLayout() {
        int h=getHeight();
        turno.setBounds(16,70,254,23);
        aviso.setBounds(35,96,228,20);
        for(int i=0;i<2;i++) {
            int y=136+i*90;
            nombres[i].setBounds(95,y+10,98,28);
            relojes[i].setHorizontalAlignment(SwingConstants.RIGHT);
            relojes[i].setBounds(195,y+10,61,28);
            bajas[i].setBounds(28,y+45,228,24);
        }
        scroll.setBounds(20,350,244,h-468);
        for(int i=0;i<4;i++) botones[i].setBounds(15+i%2*131,h-99+i/2*38,123,31);
        audio.setBounds(12,h-27,112,24);
    }

    public void actualizar(Partida partida,int origen) {
        Tablero t=partida.tablero;
        activo=t.estaTerminada()?-1:t.turno().ordinal();
        turno.setText(t.estaTerminada()?"FIN DE PARTIDA":partida.juegaCPU()?"CPU PENSANDO…":
                t.esTurnoBlancas()?"JUEGAN BLANCAS":"JUEGAN NEGRAS");
        String estado=t.getMensaje();
        if (origen>=0) estado="Elige el destino de "+Movimiento.nombre(origen);
        aviso.setText(estado);
        aviso.setToolTipText(estado);
        for(Color c:Color.values()) {
            int i=c.ordinal();
            nombres[i].setText(partida.nombre(c));
            nombres[i].setToolTipText(partida.nombre(c));
            String perdidas="";
            for(Pieza pieza:t.capturas()) if(pieza.color==c) perdidas+=pieza.icono();
            bajas[i].setText("Bajas: "+(perdidas.isEmpty()?"–":perdidas));
            bajas[i].setToolTipText(bajas[i].getText());
        }
        historial.actualizar(t);
        relojes(partida);
        repaint();
    }

    public void relojes(Partida p) {
        for(Color c:Color.values()) {
            long s=(p.restante(c)+999)/1000;
            boolean libre=s==0 && p.tablero.estado()!=EstadoPartida.TIEMPO &&
                    p.tablero.estado()!=EstadoPartida.EMPATE_TIEMPO;
            JLabel reloj=relojes[c.ordinal()];
            int tam=libre?23:16;
            if(reloj.getFont().getSize()!=tam) reloj.setFont(fuente(tam,true));
            reloj.setText(libre?"∞":String.format("%02d:%02d",s/60,s%60));
        }
    }

    private static Graphics2D pincel(Graphics g) {
        Graphics2D p=(Graphics2D)g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return p;
    }
    private static void caja(Graphics2D p,int x,int y,int w,int h,int radio,int fondo,int borde) {
        p.setColor(new java.awt.Color(fondo));
        p.fillRoundRect(x,y,w,h,radio,radio);
        p.setColor(new java.awt.Color(borde));
        p.drawRoundRect(x,y,w,h,radio,radio);
    }

    protected void paintChildren(Graphics g) {
        Graphics2D p=pincel(g);
        super.paintChildren(p);
        p.dispose();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D p=pincel(g);
        caja(p,0,0,283,getHeight()-1,25,0x152936,0x304857);
        p.setColor(MENTA);
        p.setFont(new Font("Segoe UI Symbol",Font.PLAIN,27));
        p.drawString("♛",16,42);
        p.setFont(fuente(29,true));
        p.drawString("PokeFica",52,43);
        caja(p,202,21,66,21,20,0x1b454b,0x326065);
        p.setColor(MENTA);
        p.setFont(fuente(11,true));
        p.drawString("AJEDREZ",211,36);
        p.setColor(new java.awt.Color(0x2d4553));
        p.drawLine(15,60,268,60);
        caja(p,15,95,253,22,21,0x193f44,0x285657);
        p.setColor(MENTA);
        p.fillOval(23,103,7,7);
        for(int i=0;i<2;i++) {
            int y=136+90*i;
            caja(p,15,y,253,79,18,activo==i?0x1b4045:0x202b3d,activo==i?0x367277:0x394354);
            caja(p,27,y+10,32,32,32,0x132432,activo==i?0x387873:0x434961);
            Sprite avatar=i==0?Sprite.PIKACHU:Sprite.MEWTWO;
            if(avatar.disponible()) avatar.pintar(p,"Idle",0,0,43,y+25,30);
            caja(p,66,y+14,22,22,9,i==0?0xc9f5e8:0x41465f,i==0?0xc9f5e8:0x41465f);
            p.setColor(i==0?new java.awt.Color(0x11393e):TEXTO);
            p.setFont(fuente(12,true));
            p.drawString(i==0?"B":"N",72,y+30);
        }
        p.setFont(fuente(12,true));
        p.setColor(SUAVE);
        p.drawString("MOVIMIENTOS",15,334);
        caja(p,15,345,253,getHeight()-458,15,0x1d3241,0x354d5c);
        p.dispose();
    }

    private JButton boton(String nombre,String icono) {
        JButton b=new JButton(nombre) {
            protected void paintComponent(Graphics g) {
                Graphics2D p=pincel(g);
                boolean principal=this==botones[3];
                boolean foco=getModel().isRollover() || hasFocus();
                caja(p,1,1,getWidth()-3,getHeight()-3,12,principal?0x54dbba:foco?0x29505b:0x1d3342,
                        foco?0xb0ffef:principal?0x55e6c2:0x3d5664);
                if(getModel().isPressed()) p.translate(0,1);
                p.setColor(principal?new java.awt.Color(0x123737):new java.awt.Color(0xace0de));
                p.setFont(fuente(13,true));
                int x=(getWidth()-p.getFontMetrics().stringWidth(nombre)-20)/2;
                p.drawString(nombre,x+20,20);
                p.setFont(new Font("Segoe UI Symbol",Font.PLAIN,16));
                p.drawString(icono,x,21);
                p.dispose();
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(b);
        return b;
    }

    private static class Marca implements Icon {
        public int getIconWidth(){ return 16; }
        public int getIconHeight(){ return 16; }
        public void paintIcon(Component c,Graphics g,int x,int y) {
            Graphics2D p=pincel(g);
            p.translate(x,y);
            boolean encendido=((JCheckBox)c).isSelected();
            caja(p,1,1,13,13,4,encendido?0x59ddbf:0x203946,0x59ddbf);
            if(encendido) {
                p.setColor(new java.awt.Color(0x153341));
                p.setStroke(new BasicStroke(2));
                p.drawPolyline(new int[]{3,7,12},new int[]{7,11,4},3);
            }
            p.dispose();
        }
    }

    private class Historial extends JPanel {
        private String[] jugadas=new String[0];

        void actualizar(Tablero t) {
            var movimientos=t.movimientos();
            boolean seguir=movimientos.size()!=jugadas.length;
            jugadas=new String[movimientos.size()];
            int i=0;
            for(Movimiento m:movimientos) jugadas[i++]=m.toString();
            setPreferredSize(new Dimension(200,30*((i+1)/2)));
            revalidate();
            repaint();
            if(seguir) SwingUtilities.invokeLater(()->{
                JScrollBar barra=scroll.getVerticalScrollBar();
                barra.setValue(barra.getMaximum());
            });
        }

        protected void paintComponent(Graphics g) {
            Graphics2D p=pincel(g);
            p.setColor(new java.awt.Color(0x1d3241));
            p.fillRect(0,0,getWidth(),getHeight());
            p.setFont(fuente(13,false));
            if(jugadas.length==0) {
                p.setColor(SUAVE);
                p.drawString("Sin movimientos",10,22);
            }
            for(int i=0;i<jugadas.length;i+=2) {
                int y=i/2*30+20;
                p.setColor(SUAVE);
                p.drawString((i/2+1)+".",8,y);
                p.setColor(TEXTO);
                p.drawString(jugadas[i],49,y);
                if(i+1<jugadas.length) p.drawString(jugadas[i+1],getWidth()-68,y);
                p.setColor(new java.awt.Color(0x2a4350));
                p.drawLine(6,y+9,getWidth()-6,y+9);
            }
            p.dispose();
        }
    }
}
