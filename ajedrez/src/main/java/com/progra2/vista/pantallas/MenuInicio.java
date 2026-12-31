package com.progra2.vista.pantallas;

import com.progra2.controlador.Controlador;
import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;

public final class MenuInicio extends JPanel {
    private static final Color CLARO=new Color(0xeaf5fc), MENTA=new Color(0x57dfc5);
    private static final Color CAMPO=new Color(0x26394b), LINEA=new Color(0x395564);
    private final JTextField blancas=campo("Jugador 1","Blancas");
    private final JTextField negras=campo("Jugador 2","Negras");
    private final JCheckBox cpu=new JCheckBox("Jugar contra la computadora");
    private final int[] minutos={0,3,5,10,15,30,60};
    private final JComboBox<String> tiempo=new JComboBox<>(new String[]{
        "Sin reloj","3 minutos","5 minutos","10 minutos","15 minutos","30 minutos","60 minutos"});
    private final JButton iniciar, cargar, victorias;
    private final Portada portada=new Portada();
    private int x,y,ancho;

    public MenuInicio(Controlador control) {
        setLayout(null);
        add(portada);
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
        tiempo.setFont(fuente(15,false));
        tiempo.setBackground(CAMPO);
        tiempo.setForeground(CLARO);
        tiempo.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        add(tiempo);
        iniciar=boton("Iniciar partida",true);
        cargar=boton("Cargar partida",false);
        victorias=boton("Clasificación",false);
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
        campo.setFont(fuente(15,false));
        campo.setForeground(CLARO);
        campo.setCaretColor(MENTA);
        campo.setDisabledTextColor(new Color(0x889aaa));
        campo.setBorder(null);
        return campo;
    }

    public void doLayout() {
        int total=Math.min(990,getWidth()*94/100);
        int espacio=Math.min(54,total/18);
        int tarjeta=Math.max(362,(total-espacio)*4/9);
        int izquierda=(getWidth()-total)/2;
        int dibujo=total-tarjeta-espacio;
        portada.setBounds(izquierda,0,dibujo,getHeight());
        x=izquierda+dibujo+espacio+28;
        y=(getHeight()-482)/2;
        ancho=tarjeta-56;
        int mitad=(ancho-10)/2;
        cpu.setBounds(x,y+91,ancho,68);
        blancas.setBounds(x+14,y+198,mitad-28,44);
        negras.setBounds(x+mitad+24,y+198,mitad-28,44);
        tiempo.setBounds(x+12,y+284,ancho-17,39);
        iniciar.setBounds(x,y+343,ancho,48);
        cargar.setBounds(x,y+404,mitad,45);
        victorias.setBounds(x+mitad+10,y+404,mitad,45);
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
                if (principal) p.setPaint(new GradientPaint(0,0,new Color(0x64eccd),w,0,new Color(0x2bcaac)));
                else p.setColor(new Color(0x203643));
                p.fillRoundRect(1,1,w-2,h-2,15,15);
                if (activo) {
                    p.setColor(new Color(255,255,255,27));
                    p.fillRoundRect(1,1,w-2,h-2,15,15);
                }
                if (getModel().isPressed()) p.translate(0,1);
                p.setColor(activo?CLARO:principal?MENTA:new Color(0x37616b));
                p.drawRoundRect(1,1,w-3,h-3,15,15);
                p.setFont(fuente(principal?16:14,true));
                int inicio=(w-p.getFontMetrics().stringWidth(nombre))/2;
                p.setColor(principal?new Color(0x092c31):CLARO);
                if (principal) {
                    p.fillPolygon(new int[]{inicio-15,inicio-15,inicio-4},new int[]{cy-7,cy+7,cy},3);
                    inicio+=11;
                }
                p.drawString(nombre,inicio,cy+5);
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

    private void fondoInicio(Graphics2D p) {
        int w=getWidth(),h=getHeight();
        p.setColor(new Color(0x0e1728));
        p.fillRect(0,0,w,h);
        p.setPaint(new RadialGradientPaint(w*.08f,h*.8f,w*.54f,
                new float[]{0,1},new Color[]{new Color(0x17424a),new Color(23,66,74,0)}));
        p.fillRect(0,0,w,h);
        p.setPaint(new RadialGradientPaint(w*.95f,h*.08f,w*.49f,
                new float[]{0,1},new Color[]{new Color(0x133e45),new Color(19,62,69,0)}));
        p.fillRect(0,0,w,h);
        for(int i=0;i<w;i+=45) {
            for(int j=0;j<h;j+=45) {
                if((i/45+j/45)%2==0) {
                    int alfa=(int)(12*Math.abs(1-i/(double)w-j/(double)h));
                    p.setColor(new Color(114,255,222,alfa));
                    p.fillRect(i,j,45,45);
                }
            }
        }
    }

    private void entrada(Graphics2D p,JTextField campo,String texto,String peon) {
        int izq=campo.getX()-14;
        p.setColor(CLARO);
        p.setFont(new Font("Segoe UI Symbol",Font.PLAIN,16));
        p.drawString(peon,izq,y+189);
        p.setFont(fuente(14,true));
        p.drawString(texto,izq+18,y+189);
        p.setColor(CAMPO);
        p.fillRoundRect(izq,y+198,campo.getWidth()+28,44,19,19);
        p.setColor(campo.hasFocus()?MENTA:LINEA);
        p.drawRoundRect(izq,y+198,campo.getWidth()+28,44,19,19);
    }

    protected void paintComponent(Graphics g) {
        Graphics2D p=pincel(g);
        fondoInicio(p);
        p.setColor(new Color(5,12,23,52));
        p.fillRoundRect(x-30,y+7,ancho+60,482,44,44);
        p.setPaint(new GradientPaint(x,y,new Color(0x1c3343),x+ancho,y+482,new Color(0x142333)));
        p.fillRoundRect(x-28,y,ancho+56,482,44,44);
        p.setColor(new Color(0x345463));
        p.drawRoundRect(x-28,y,ancho+56,482,44,44);
        p.drawLine(x,y+75,x+ancho,y+75);
        p.setColor(CLARO);
        p.setFont(fuente(26,true));
        p.drawString("Nueva partida",x,y+54);
        p.setColor(new Color(0x203f48));
        p.fillRoundRect(x,y+91,ancho,68,22,22);
        p.setColor(cpu.hasFocus()?MENTA:new Color(0x345b64));
        p.drawRoundRect(x,y+91,ancho,68,22,22);
        p.setFont(fuente(14,true));
        p.setColor(CLARO);
        p.drawString(cpu.getText(),x+15,y+121);
        p.setFont(fuente(12,false));
        p.setColor(new Color(0xa6bdca));
        p.drawString(cpu.isSelected()?"La IA juega con negras":"Dos jugadores locales",x+15,y+140);
        p.setColor(cpu.isSelected()?MENTA:new Color(0x526877));
        p.fillRoundRect(x+ancho-58,y+113,43,24,24,24);
        p.setColor(Color.WHITE);
        p.fillOval(x+ancho-(cpu.isSelected()?36:55),y+116,18,18);
        entrada(p,blancas,"Blancas","♙");
        entrada(p,negras,"Negras","♟");
        p.setFont(fuente(14,true));
        p.setColor(CLARO);
        p.drawString("Tiempo por jugador",x,y+273);
        p.setColor(CAMPO);
        p.fillRoundRect(x,y+281,ancho,45,19,19);
        p.setColor(tiempo.hasFocus()?MENTA:LINEA);
        p.drawRoundRect(x,y+281,ancho,45,19,19);
        p.dispose();
    }
}
