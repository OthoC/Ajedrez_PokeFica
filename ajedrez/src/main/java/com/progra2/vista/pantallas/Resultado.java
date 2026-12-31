package com.progra2.vista.pantallas;

import com.progra2.vista.VentanaAjedrez;
import com.progra2.vista.animaciones.Sprite;

import com.progra2.controlador.Controlador;
import com.progra2.modelo.Partida;
import java.awt.*;
import javax.swing.*;

public final class Resultado extends JPanel {
    private static final Color MENTA=new Color(0x62e9ca), ORO=new Color(0xffd677);
    private final JButton revancha=boton("Revancha",true);
    private final JButton revisar=boton("Ver tablero",false);
    private final JButton menu=boton("Menú principal",false);
    private final JLabel nombre=new JLabel("",SwingConstants.CENTER);
    private final Timer reloj=new Timer(33,e->repaint());
    private boolean empate;
    private String motivo="", resumen="";
    private long inicio;

    public Resultado(Controlador control,VentanaAjedrez vista) {
        setLayout(null);
        nombre.setForeground(Color.WHITE);
        nombre.putClientProperty("html.disable",Boolean.TRUE);
        add(nombre);
        revancha.addActionListener(e->control.revancha());
        revisar.addActionListener(e->vista.verTablero());
        menu.addActionListener(e->control.menu());
        addHierarchyListener(e->{
            if (isShowing()) reloj.start();
            else reloj.stop();
        });
    }

    public void mostrar(Partida partida) {
        var tablero=partida.tablero;
        var ganador=tablero.ganador();
        empate=ganador==null;
        String titulo=empate?"Tablas":partida.nombre(ganador);
        nombre.setText(titulo);
        nombre.setToolTipText(titulo);
        int tam=36;
        while(tam>16 && nombre.getFontMetrics(fuente(tam)).stringWidth(titulo)>450) tam--;
        nombre.setFont(fuente(tam));
        motivo=tablero.getMensaje();
        int turnos=tablero.movimientos().size(), capturas=tablero.capturas().size();
        resumen=turnos+(turnos==1?" movimiento":" movimientos")+"     ·     "+
                capturas+(capturas==1?" captura":" capturas");
        inicio=System.nanoTime();
        repaint();
    }

    public void doLayout() {
        int x=getWidth()/2-250,y=getHeight()/2-248;
        nombre.setBounds(x+25,y+62,450,50);
        revancha.setBounds(x+36,y+358,428,46);
        revisar.setBounds(x+36,y+416,208,44);
        menu.setBounds(x+256,y+416,208,44);
    }

    private static Font fuente(int tam) { return new Font("Segoe UI",Font.BOLD,tam); }
    private static Graphics2D pincel(Graphics g) {
        Graphics2D p=(Graphics2D)g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return p;
    }
    private static void centro(Graphics2D p,String texto,int x,int y) {
        p.drawString(texto,x-p.getFontMetrics().stringWidth(texto)/2,y);
    }

    private JButton boton(String texto,boolean principal) {
        JButton b=new JButton(texto) {
            protected void paintComponent(Graphics g) {
                Graphics2D p=pincel(g);
                int w=getWidth(),h=getHeight();
                p.setColor(new Color(0x223e4b));
                if(principal) p.setPaint(new GradientPaint(0,0,MENTA,w,0,new Color(0x23c69c)));
                p.fillRoundRect(1,1,w-2,h-2,18,18);
                p.setColor(hasFocus() || getModel().isRollover()?Color.WHITE:
                        principal?MENTA:new Color(0x40616c));
                p.drawRoundRect(1,1,w-3,h-3,18,18);
                p.setColor(principal?new Color(0x103637):Color.WHITE);
                p.setFont(fuente(15));
                centro(p,texto,w/2,h/2+(getModel().isPressed()?7:5));
                p.dispose();
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(b);
        return b;
    }

    protected void paintComponent(Graphics g) {
        Graphics2D p=pincel(g);
        MenuInicio.fondo(p,getWidth(),getHeight());
        p.translate(getWidth()/2-250,getHeight()/2-248);
        p.setColor(new Color(0,0,0,55));
        p.fillRoundRect(-4,6,508,500,32,32);
        p.setPaint(new GradientPaint(0,0,new Color(0x203b49),300,496,new Color(0x132434)));
        p.fillRoundRect(0,0,500,496,30,30);
        p.setColor(new Color(0x396471));
        p.drawRoundRect(0,0,500,496,30,30);
        p.setColor(empate?MENTA:ORO);
        p.setFont(fuente(17));
        centro(p,empate?"PARTIDA FINALIZADA":"VICTORIA",250,49);
        if (!empate) {
            estrella(p,188,43);
            estrella(p,312,43);
        }
        p.setFont(new Font("Segoe UI",Font.PLAIN,16));
        p.setColor(new Color(0xc4dce6));
        centro(p,motivo,250,135);
        double segundos=(System.nanoTime()-inicio)/1000000000.0;
        p.setPaint(new RadialGradientPaint(250,233,150,new float[]{0,1},
                new Color[]{new Color(56,211,180,75),new Color(56,211,180,0)}));
        p.fillRect(45,148,410,157);
        if (!empate) confeti(p,segundos);
        personaje(p,Sprite.PIKACHU,143,247,88,segundos);
        personaje(p,Sprite.MEWTWO,250,222,110,segundos+0.2);
        personaje(p,Sprite.MEW,357,247,88,segundos+0.4);
        p.setColor(MENTA);
        p.setFont(fuente(14));
        centro(p,resumen,250,332);
        p.dispose();
    }

    private void personaje(Graphics2D p,Sprite sprite,int x,int y,int lado,double tiempo) {
        if(!sprite.disponible()) return;
        p.setColor(new Color(8,20,35,140));
        p.fillOval(x-lado/2,y+lado/3,lado,16);
        sprite.pintar(p,empate?"Idle":"Pose",tiempo*1.25,0,x,y,lado);
    }

    private void estrella(Graphics2D p,int x,int y) {
        p.translate(x,y);
        p.fillPolygon(new int[]{0,3,9,4,6,0,-6,-4,-9,-3},
                new int[]{-9,-3,-3,1,8,4,8,1,-3,-3},10);
        p.translate(-x,-y);
    }

    private void confeti(Graphics2D p,double tiempo) {
        for(int i=0;i<38;i++) {
            int x=28+i*79%440;
            int y=154+(int)((i*43+tiempo*(40+i%5*9))%145);
            p.setColor(i%3==0?ORO:i%3==1?MENTA:new Color(0xd5aaff));
            if(i%2==0) p.fillOval(x,y,4,4);
            else p.fillPolygon(new int[]{x-2,x+2,x+5,x+1},new int[]{y,y-2,y+5,y+7},4);
        }
    }
}
