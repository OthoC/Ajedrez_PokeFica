package com.progra2.vista;

import com.progra2.controlador.Controlador;
import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;

final class MenuInicio extends JPanel {
    private static final Color CLARO=new Color(0xeaf5fc), MENTA=new Color(0x57dfc5);
    private static final Color CAMPO=new Color(0x283747), LINEA=new Color(0x435365);
    private final JTextField blancas=campo("Jugador 1","Blancas");
    private final JTextField negras=campo("Jugador 2","Negras");
    private final JCheckBox cpu=new JCheckBox("Jugar contra la computadora");
    private final int[] minutos={0,3,5,10,15,30,60};
    private final JComboBox<String> tiempo=new JComboBox<>(new String[]{
        "Sin reloj","3 minutos","5 minutos","10 minutos","15 minutos","30 minutos","60 minutos"});
    private final JButton iniciar, cargar, victorias;
    private int x,y,alto;

    MenuInicio(Controlador control) {
        setLayout(null);
        cpu.setOpaque(false);
        cpu.setContentAreaFilled(false);
        cpu.setBorderPainted(false);
        cpu.setFocusPainted(false);
        cpu.setIcon(new ImageIcon());
        cpu.setSelectedIcon(cpu.getIcon());
        cpu.setForeground(new Color(0,0,0,0));
        cpu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cpu.addActionListener(e->{
            negras.setEnabled(!cpu.isSelected());
            repaint();
        });
        add(cpu);
        add(blancas);
        add(negras);
        tiempo.getAccessibleContext().setAccessibleName("Tiempo por jugador");
        tiempo.setUI(new BasicComboBoxUI() {
            protected JButton createArrowButton() {
                JButton flecha=new JButton() {
                    protected void paintComponent(Graphics g) {
                        Graphics2D p=pincel(g);
                        p.setColor(CLARO);
                        p.translate(getWidth()/2,getHeight()/2);
                        p.drawLine(-5,-2,0,2);
                        p.drawLine(0,2,5,-2);
                        p.dispose();
                    }
                };
                flecha.setContentAreaFilled(false);
                flecha.setBorderPainted(false);
                return flecha;
            }
        });
        tiempo.setFont(fuente(13,false));
        tiempo.setBackground(CAMPO);
        tiempo.setForeground(CLARO);
        tiempo.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        add(tiempo);
        iniciar=boton("Iniciar partida",true);
        cargar=boton("Cargar partida",false);
        victorias=boton("Victorias por jugador",false);
        iniciar.addActionListener(e->control.nueva(blancas.getText(),negras.getText(),
                cpu.isSelected(),minutos[tiempo.getSelectedIndex()]));
        cargar.addActionListener(e->control.cargar());
        victorias.addActionListener(e->control.estadisticas());
        blancas.addActionListener(e->iniciar.doClick());
        negras.addActionListener(e->iniciar.doClick());
        java.awt.event.FocusAdapter foco=new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) { repaint(); }
            public void focusLost(java.awt.event.FocusEvent e) { repaint(); }
        };
        for (JComponent c:new JComponent[]{cpu,blancas,negras,tiempo}) c.addFocusListener(foco);
    }

    private static Font fuente(int tam,boolean negrita) {
        return new Font("Segoe UI",negrita?Font.BOLD:Font.PLAIN,tam);
    }

    private static JTextField campo(String valor,String nombre) {
        JTextField campo=new JTextField(valor);
        campo.getAccessibleContext().setAccessibleName(nombre);
        campo.setOpaque(false);
        campo.setFont(fuente(13,false));
        campo.setForeground(CLARO);
        campo.setCaretColor(MENTA);
        campo.setDisabledTextColor(new Color(0x889aaa));
        campo.setBorder(null);
        return campo;
    }

    // El formulario se compacta al reducir la altura de la ventana.
    public void doLayout() {
        x=(getWidth()-326)/2;
        alto=Math.min(464,getHeight()-110);
        y=(getHeight()-alto+116)/2;
        if (alto<460) y=getHeight()-alto-12;
        colocar(cpu,24,58);
        colocar(blancas,124,38);
        colocar(negras,203,38);
        colocar(tiempo,257,35);
        colocar(iniciar,307,39);
        colocar(cargar,357,36);
        colocar(victorias,404,36);
    }

    private void colocar(JComponent c,int inicio,int altura) {
        int margen=c==tiempo?34:c instanceof JTextField?12:0;
        int derecha=c==tiempo?5:c instanceof JTextField?43:0;
        int borde=c==tiempo?2:0;
        c.setBounds(x+margen,y+inicio*alto/464+borde,326-margen-derecha,altura*alto/464-2*borde);
    }

    private static Graphics2D pincel(Graphics g) {
        Graphics2D p=(Graphics2D)g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        p.setStroke(new BasicStroke(1.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        return p;
    }

    private JButton boton(String nombre,boolean principal) {
        JButton b=new JButton(nombre) {
            protected void paintComponent(Graphics g) {
                Graphics2D p=pincel(g);
                int w=getWidth(),h=getHeight(),cy=h/2;
                boolean activo=getModel().isRollover() || hasFocus();
                if (principal) p.setPaint(new GradientPaint(0,0,MENTA,w,0,new Color(0x21bc90)));
                else p.setColor(new Color(0x203e49));
                p.fillRoundRect(1,1,w-2,h-2,15,15);
                if (activo) {
                    p.setColor(new Color(255,255,255,27));
                    p.fillRoundRect(1,1,w-2,h-2,15,15);
                }
                if (getModel().isPressed()) p.translate(0,1);
                p.setColor(activo?CLARO:principal?MENTA:new Color(0x37616b));
                p.drawRoundRect(1,1,w-3,h-3,15,15);
                p.setFont(fuente(13,true));
                int izq=(w-p.getFontMetrics().stringWidth(nombre)-24)/2;
                p.setColor(principal?new Color(0x103634):CLARO);
                p.drawString(nombre,izq+24,cy+5);
                p.translate(izq,cy);
                if (principal) {
                    p.drawPolygon(new int[]{1,1,12},new int[]{-7,7,0},3);
                } else {
                    p.setColor(new Color(0x92dfda));
                    if (this==cargar) {
                        p.drawPolyline(new int[]{0,0,5,8,14,14},new int[]{6,-6,-6,-3,-3,0},6);
                        p.drawPolygon(new int[]{0,3,16,13},new int[]{6,-1,-1,6},4);
                    } else {
                        p.drawOval(3,-2,10,10);
                        p.drawPolyline(new int[]{5,0,5,8,11,16,11},new int[]{-1,-7,-7,-3,-7,-7,-1},7);
                        p.fillOval(7,2,3,3);
                    }
                }
                p.dispose();
            }
        };
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        add(b);
        return b;
    }

    static void fondo(Graphics2D p,int w,int h) {
        p.setColor(new Color(0x111929));
        p.fillRect(0,0,w,h);
        for (int i=0;i<w;i+=38) {
            for (int j=0;j<h;j+=38) {
                double distancia=Math.min(Math.hypot(i-w+74,j-42),Math.hypot(i-40,j-h+72));
                double luz=Math.max(0,1-distancia/325);
                int fuerza=(i/38+j/38)%2==0?78:43;
                p.setColor(new Color(39,180,156,(int)(luz*fuerza)));
                p.fillRect(i,j,38,38);
                double borde=Math.max(0,1-Math.hypot(Math.min(i,w-i),Math.min(j,h-j))/350);
                p.setColor(new Color(105,207,197,(int)(18*borde)));
                p.drawRect(i,j,38,38);
            }
        }
        p.setColor(new Color(91,202,189,35));
        p.setStroke(new BasicStroke(3));
        emblema(p,100,75,-0.3);
        emblema(p,w-101,h-89,0.3);
        emblema(p,w-68,83,-0.2);
        emblema(p,74,h-72,0.2);
        p.setStroke(new BasicStroke(1.3f));
    }

    private static void emblema(Graphics2D p,int cx,int cy,double angulo) {
        Graphics2D g=(Graphics2D)p.create();
        g.translate(cx,cy);
        g.rotate(angulo);
        g.drawOval(-32,-32,64,64);
        g.drawOval(-12,-12,24,24);
        g.drawOval(-6,-6,12,12);
        for (int i=-3;i<=3;i+=6) {
            g.drawLine(-32,i,-12,i);
            g.drawLine(12,i,32,i);
        }
        g.dispose();
    }

    private void titulo(Graphics2D p) {
        int centro=getWidth()/2;
        int base=y-(y>=130?74:49);
        p.setFont(fuente(y>=130?45:33,true));
        int inicio=centro-p.getFontMetrics().stringWidth("PokeFica")/2-17;
        p.setPaint(new GradientPaint(inicio,0,new Color(0x65e7ac),centro+110,0,new Color(0x45bfbd)));
        p.drawString("PokeFica",inicio,base);
        p.setFont(new Font("Segoe UI Symbol",Font.PLAIN,32));
        p.drawString("♘",2*centro-inicio-33,base);
        p.setFont(fuente(14,false));
        p.setColor(new Color(0xa1dcd7));
        String subtitulo="A J E D R E Z   /   P A R T I D A   L O C A L";
        p.drawString(subtitulo,centro-p.getFontMetrics().stringWidth(subtitulo)/2,base+26);
        p.setColor(MENTA);
        p.fillRoundRect(centro-40,y-(y>=130?27:12),80,3,3,3);
    }

    private void entrada(Graphics2D p,JComponent c) {
        int arriba=c.getY(),h=c.getHeight(),cy=arriba+h/2;
        p.setColor(CAMPO);
        p.fillRoundRect(x,arriba,326,h,14,14);
        p.setColor(c.hasFocus()?MENTA:LINEA);
        p.drawRoundRect(x,arriba,326,h,14,14);
        if (c==tiempo) {
            p.setColor(new Color(0x95d3d0));
            p.drawOval(x+14,cy-6,12,12);
            p.drawLine(x+20,cy,x+20,cy-4);
            p.drawLine(x+20,cy,x+23,cy+1);
            p.drawLine(x+18,cy-9,x+22,cy-9);
            return;
        }
        p.setColor(LINEA);
        p.drawLine(x+287,arriba+1,x+287,arriba+h-1);
        p.setColor(new Color(0xa5b7c4));
        p.drawOval(x+303,cy-8,7,7);
        p.drawArc(x+300,cy+1,13,10,0,180);
        p.drawLine(x+300,cy+6,x+313,cy+6);
        p.setFont(new Font("Segoe UI Symbol",Font.PLAIN,18));
        p.setColor(CLARO);
        p.drawString(c==blancas?"♙":"♟",x,arriba-8);
        p.setFont(fuente(13,true));
        p.drawString(c==blancas?"Blancas":"Negras",x+25,arriba-10);
    }

    protected void paintComponent(Graphics g) {
        Graphics2D p=pincel(g);
        fondo(p,getWidth(),getHeight());
        titulo(p);
        p.setColor(new Color(0,0,0,48));
        p.fillRoundRect(x-27,y+5,380,alto+3,28,28);
        p.setPaint(new GradientPaint(x,y,new Color(0x1c3040),x+300,y+alto,new Color(0x162535)));
        p.fillRoundRect(x-24,y,374,alto,25,25);
        p.setColor(new Color(0x32505c));
        p.drawRoundRect(x-24,y,374,alto,25,25);
        int cy=cpu.getY()+cpu.getHeight()/2;
        p.setColor(new Color(0x203743));
        p.fillRoundRect(x,cpu.getY(),326,cpu.getHeight(),15,15);
        p.setColor(cpu.hasFocus()?MENTA:new Color(0x355762));
        p.drawRoundRect(x,cpu.getY(),326,cpu.getHeight(),15,15);
        p.setColor(new Color(0x9ee2dc));
        p.drawRoundRect(x+14,cy-7,16,11,2,2);
        p.drawLine(x+22,cy+4,x+22,cy+7);
        p.drawLine(x+16,cy+7,x+28,cy+7);
        p.setFont(fuente(13,true));
        p.setColor(CLARO);
        p.drawString(cpu.getText(),x+42,cy-2);
        p.setFont(fuente(12,false));
        p.setColor(new Color(0xa6bcc5));
        p.drawString(cpu.isSelected()?"La IA juega con negras":"Dos jugadores locales",x+42,cy+14);
        p.setColor(cpu.isSelected()?MENTA:new Color(0x546979));
        p.fillRoundRect(x+272,cy-11,41,22,22,22);
        p.setColor(Color.WHITE);
        p.fillOval(x+(cpu.isSelected()?293:275),cy-8,16,16);
        entrada(p,blancas);
        entrada(p,negras);
        entrada(p,tiempo);
        // Resplandor alrededor de la acción principal.
        p.setColor(new Color(55,236,188,6));
        for (int i=12;i>0;i-=2) {
            p.fillRoundRect(x-i,iniciar.getY()-i,326+2*i,iniciar.getHeight()+2*i,16+i,16+i);
        }
        p.dispose();
    }
}
