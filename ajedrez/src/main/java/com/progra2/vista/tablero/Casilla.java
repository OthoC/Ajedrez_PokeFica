package com.progra2.vista.tablero;

import java.awt.*;
import javax.swing.JButton;

public final class Casilla extends JButton {
    private final int indice;

    public Casilla(int indice) {
        this.indice=indice;
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(new Font("Segoe UI Symbol",Font.BOLD,18));
    }

    protected void paintComponent(Graphics g) {
        int lado=getWidth();
        Graphics2D p=(Graphics2D)g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        p.setColor(getBackground());
        p.fillRect(0,0,lado,lado);
        boolean clara=getBackground().getGreen()>145;
        p.setColor(clara?new Color(16,67,67,54):new Color(192,244,225,52));
        // Se repite el mismo adorno en los cuatro lados.
        for(int i=0;i<4;i++) {
            p.drawLine(12,4,lado-12,4);
            p.drawArc(-4,-4,16,16,270,90);
            p.drawOval(4,4,4,4);
            p.rotate(Math.PI/2,lado/2.0,lado/2.0);
        }
        if (getModel().isRollover() || hasFocus()) {
            p.setColor(new Color(176,255,233,85));
            p.fillRect(0,0,lado,lado);
            p.setColor(new Color(220,255,243));
            p.setStroke(new BasicStroke(2));
            p.drawRect(1,1,lado-2,lado-2);
        }
        p.setFont(new Font("Segoe UI",Font.BOLD,11));
        p.setColor(getBackground());
        if (indice%8==0) p.fillRect(1,1,12,14);
        if (indice/8==7) p.fillRect(lado-13,lado-14,12,13);
        p.setColor(clara?new Color(0x183e46):new Color(0xd2eee6));
        if (indice%8==0) p.drawString(""+(8-indice/8),4,12);
        if (indice/8==7) p.drawString(""+(char)('a'+indice%8),lado-11,lado-4);
        p.dispose();
        super.paintComponent(g);
    }
}
