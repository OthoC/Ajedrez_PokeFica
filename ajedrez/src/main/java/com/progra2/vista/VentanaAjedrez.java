package com.progra2.vista;

import com.progra2.modelo.piezas.Pieza;
import com.progra2.modelo.piezas.Rey;
import com.progra2.vista.animaciones.Sprite;
import com.progra2.vista.pantallas.Clasificacion;
import com.progra2.vista.pantallas.MenuInicio;
import com.progra2.vista.pantallas.Resultado;
import com.progra2.vista.tablero.Casilla;
import com.progra2.vista.tablero.Ficha;
import com.progra2.vista.tablero.PanelPartida;
import com.progra2.vista.tablero.TableroAnimado;

import com.progra2.controlador.Controlador;
import com.progra2.modelo.*;
import javax.swing.*;
import javax.sound.sampled.*;
import java.awt.*;
import java.util.Map;

public class VentanaAjedrez extends JPanel {
    private static final java.awt.Color FONDO=new java.awt.Color(0x10232f);
    private final Controlador control=new Controlador(this);
    private final CardLayout cartas=new CardLayout();
    private final JPanel raiz=new JPanel(cartas);
    private final Clasificacion victorias=new Clasificacion(this);
    private final TableroAnimado tablero=new TableroAnimado();
    private final JButton[] casillas=new JButton[64];
    private final PanelPartida lateral=new PanelPartida(control);
    private final Resultado resultado=new Resultado(control,this);

    public VentanaAjedrez() {
        setLayout(new BorderLayout());
        add(raiz);
        raiz.add(new MenuInicio(control),"menu");
        raiz.add(resultado,"resultado");
        raiz.add(victorias,"victorias");
        raiz.add(juego(),"juego");
    }

    private static JPanel panel(LayoutManager layout) {
        JPanel p=new JPanel(layout);
        p.setBackground(FONDO);
        return p;
    }
    private JPanel juego() {
        JPanel p=panel(new BorderLayout(14,10));
        p.setBorder(BorderFactory.createEmptyBorder(14,18,12,10));

        for (int i=0;i<64;i++) {
            int indice=i;
            JButton b=new Casilla(indice);
            b.setFocusPainted(false);
            b.addActionListener(e->control.pulsar(indice));
            b.setMargin(new Insets(0,0,0,0));
            b.setOpaque(false);
            casillas[i]=b;
            tablero.add(b);
        }
        JPanel marco=new JPanel(null) {
            public void doLayout() {
                int lado=Math.min(getWidth()-6,getHeight()-6)/8*8;
                tablero.setBounds((getWidth()-lado)/2,(getHeight()-lado)/2,lado,lado);
            }
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new java.awt.Color(0x397776));
                g.fillRoundRect(tablero.getX()-3,tablero.getY()-3,
                        tablero.getWidth()+6,tablero.getHeight()+6,14,14);
            }
        };
        marco.setBackground(FONDO);
        marco.add(tablero);
        p.add(marco);
        p.add(lateral,BorderLayout.EAST);
        return p;
    }

    public boolean animando() { return tablero.ocupado(); }
    public void cancelarAnimacion() { tablero.cancelar(); }
    public boolean animar(Movimiento m,Pieza origen,Pieza destino,int casilla,Runnable fin) {
        if (Sprite.de(origen)==null && Sprite.de(destino)==null) return false;
        tablero.iniciar(m,origen,destino,casilla,fin);
        return true;
    }
    public void menu() { cartas.show(raiz,"menu"); }
    public void resultado(Partida partida) {
        resultado.mostrar(partida);
        cartas.show(raiz,"resultado");
    }
    public void verTablero() { cartas.show(raiz,"juego"); }
    public void dibujar(Partida partida,int origen) {
        cartas.show(raiz,"juego");
        Tablero t=partida.tablero;
        tablero.actualizar(t,origen);
        lateral.actualizar(partida,origen);
        for (int i=0;i<64;i++) {
            JButton b=casillas[i];
            Pieza pieza=t.pieza(i);
            boolean destino=origen>=0 && t.legal(origen,i);
            int fondo=(i/8+i%8)%2==0?0xc8e9dc:0x295461;
            if (destino) fondo=pieza==null?0x99e6a6:0xffb279;
            if (pieza instanceof Rey && t.estaEnJaque(pieza.esBlanca())) fondo=0xef7376;
            b.setBackground(new java.awt.Color(fondo));
            b.setBorder(i==origen?BorderFactory.createLineBorder(new java.awt.Color(0xffce55),5):
                    BorderFactory.createEmptyBorder());
            boolean animada=Sprite.de(pieza)!=null;
            b.setIcon(pieza==null || animada || tablero.ocultar(i)?null:new Ficha(pieza));
            b.setText(destino && pieza==null?"●":"");
            b.setForeground(FONDO);
            String descripcion=Movimiento.nombre(i)+(pieza==null?"":" · "+pieza.getTipo()+" · "+pieza.getPokemon());
            b.setToolTipText(descripcion);
            b.getAccessibleContext().setAccessibleName(descripcion);
        }
    }

    public void relojes(Partida p) { lateral.relojes(p); }

    public char promocion() {
        String[] opciones={"Reina","Torre","Alfil","Caballo"};
        int i=JOptionPane.showOptionDialog(this,"Elige una pieza","Promoción",JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,null,opciones,opciones[0]);
        return i<0?' ':"qrbn".charAt(i);
    }
    public void aviso(String texto) { JOptionPane.showMessageDialog(this,texto,"PokeFica",JOptionPane.INFORMATION_MESSAGE); }
    public boolean confirmar(String texto) {
        return JOptionPane.showConfirmDialog(this,texto,"PokeFica",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }
    public void clasificacion(Map<String,Integer> puntos) {
        String[] nombres=new String[puntos.size()];
        int[] totales=new int[puntos.size()];
        int i=0;
        for (String nombre:puntos.keySet()) {
            nombres[i]=nombre;
            totales[i]=puntos.get(nombre);
            i++;
        }
        victorias.mostrar(nombres,totales);
        cartas.show(raiz,"victorias");
    }

    public void sonido(int tipo) {
        if (!lateral.sonidoActivo()) return;
        Thread hilo=new Thread(()->{
            AudioFormat formato=new AudioFormat(16000,8,1,true,false);
            byte[] datos=new byte[800*tipo];
            for (int i=0;i<datos.length;i++)
                datos[i]=(byte)(70*Math.sin(i*0.29/tipo)*Math.exp(-5.0*i/datos.length));
            try (SourceDataLine linea=AudioSystem.getSourceDataLine(formato)) {
                linea.open(formato);
                linea.start();
                linea.write(datos,0,datos.length);
                linea.drain();
            } catch (LineUnavailableException | IllegalArgumentException ignored) {
                // El juego sigue disponible en equipos sin salida de audio.
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }
}
