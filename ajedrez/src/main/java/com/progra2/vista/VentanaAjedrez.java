package com.progra2.vista;

import com.progra2.controlador.Controlador;
import com.progra2.modelo.*;
import com.progra2.modelo.Color;
import javax.swing.*;
import javax.sound.sampled.*;
import java.awt.*;
import java.util.Map;

public class VentanaAjedrez extends JPanel {
    private static final java.awt.Color FONDO=new java.awt.Color(0x142738),
            TEXTO=new java.awt.Color(0xf5f4e9), MENTA=new java.awt.Color(0x84ecc5);
    private final Controlador control=new Controlador(this);
    private final CardLayout cartas=new CardLayout();
    private final JPanel raiz=new JPanel(cartas);
    private final TableroAnimado tablero=new TableroAnimado();
    private final JButton[] casillas=new JButton[64];
    private final JLabel[] relojes={etiqueta("",17),etiqueta("",17)};
    private final JLabel[] bajas={etiqueta("",15),etiqueta("",15)};
    private final JLabel turno=etiqueta("",19), mensaje=etiqueta("",14);
    private final JTextArea historial=new JTextArea();
    private final JCheckBox audio=new JCheckBox("Sonido",true);

    public VentanaAjedrez() {
        setLayout(new BorderLayout());
        add(raiz);
        raiz.add(inicio(),"menu");
        raiz.add(juego(),"juego");
    }

    private static JPanel panel(LayoutManager layout) {
        JPanel p=new JPanel(layout);
        p.setBackground(FONDO);
        return p;
    }
    private static JLabel etiqueta(String texto,int tam) {
        JLabel l=new JLabel(texto);
        l.setForeground(TEXTO);
        l.setFont(new Font("SansSerif",Font.BOLD,tam));
        return l;
    }
    private static JButton boton(String texto,Runnable accion) {
        JButton b=new JButton(texto);
        b.setBackground(MENTA);
        b.setForeground(FONDO);
        b.setFocusPainted(false);
        b.addActionListener(e->accion.run());
        return b;
    }
    private JPanel inicio() {
        JPanel p=panel(new GridBagLayout()), opciones=panel(new GridLayout(0,1,0,9));
        JLabel titulo=etiqueta("PokeFica",42);
        titulo.setForeground(MENTA);
        opciones.add(titulo);
        opciones.add(etiqueta("AJEDREZ    /    Partida local",15));
        JTextField b=new JTextField("Jugador 1"), n=new JTextField("Jugador 2");
        JCheckBox cpu=new JCheckBox("Jugar contra la computadora");
        cpu.addActionListener(e->n.setEnabled(!cpu.isSelected()));
        opciones.add(cpu);
        opciones.add(etiqueta("Blancas",14));
        opciones.add(b);
        opciones.add(etiqueta("Negras",14));
        opciones.add(n);
        Integer[] tiempos={0,3,5,10,15,30,60};
        JComboBox<String> tiempo=new JComboBox<>(new String[]{"Sin reloj","3 minutos","5 minutos","10 minutos",
                "15 minutos","30 minutos","60 minutos"});
        opciones.add(tiempo);
        opciones.add(boton("Iniciar partida",()->control.nueva(b.getText(),n.getText(),cpu.isSelected(),
                tiempos[tiempo.getSelectedIndex()])));
        opciones.add(boton("Cargar partida",control::cargar));
        opciones.add(boton("Victorias por jugador",control::estadisticas));
        opciones.setPreferredSize(new Dimension(340,508));
        p.add(opciones);
        return p;
    }

    private JPanel juego() {
        JPanel p=panel(new BorderLayout(18,10));
        p.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));

        for (int i=0;i<64;i++) {
            int indice=i;
            JButton b=new JButton() {
                @Override protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.setColor(FONDO);
                    g.setFont(new Font("SansSerif",Font.BOLD,11));
                    if (indice%8==0) g.drawString(""+(8-indice/8),4,13);
                    if (indice/8==7) g.drawString(Movimiento.nombre(indice).substring(0,1),
                            getWidth()-12,getHeight()-5);
                }
            };
            b.setFocusPainted(false);
            b.addActionListener(e->control.pulsar(indice));
            b.setMargin(new Insets(0,0,0,0));
            b.setOpaque(true);
            casillas[i]=b;
            tablero.add(b);
        }
        JPanel marco=new JPanel(null) {
            public void doLayout() {
                int lado=Math.min(getWidth(),getHeight())/8*8;
                tablero.setBounds((getWidth()-lado)/2,(getHeight()-lado)/2,lado,lado);
            }
        };
        marco.setBackground(FONDO);
        marco.add(tablero);
        p.add(marco);
        JPanel lateral=panel(new BorderLayout(0,10)), info=panel(new GridLayout(0,1,0,5));
        lateral.setPreferredSize(new Dimension(265,0));
        info.add(etiqueta("PokeFica",26));
        info.add(turno);
        info.add(mensaje);
        for (int i=0;i<2;i++) { info.add(relojes[i]); info.add(bajas[i]); }
        info.add(etiqueta("MOVIMIENTOS",12));
        lateral.add(info,BorderLayout.NORTH);
        historial.setEditable(false);
        historial.setFont(new Font("Monospaced",Font.PLAIN,15));
        historial.setBackground(new java.awt.Color(0x20384d));
        historial.setForeground(TEXTO);
        lateral.add(new JScrollPane(historial));
        JPanel acciones=panel(new GridLayout(0,2,6,6));
        acciones.add(boton("Deshacer",control::deshacer));
        acciones.add(boton("Guardar",control::guardar));
        acciones.add(boton("Reiniciar",control::reiniciar));
        acciones.add(boton("Menú",control::menu));
        acciones.add(audio);
        lateral.add(acciones,BorderLayout.SOUTH);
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
    public void dibujar(Partida partida,int origen) {
        cartas.show(raiz,"juego");
        Tablero t=partida.tablero;
        tablero.actualizar(t,origen);
        turno.setText(t.estaTerminada()?"Fin de partida":partida.juegaCPU()?"CPU pensando…":
                t.esTurnoBlancas()?"Juegan blancas":"Juegan negras");
        mensaje.setText(t.getMensaje());
        mensaje.setToolTipText(t.getMensaje());
        for (int i=0;i<64;i++) {
            JButton b=casillas[i];
            Pieza pieza=t.pieza(i);
            boolean destino=origen>=0 && t.legal(origen,i);
            int fondo=(i/8+i%8)%2==0?0xe6ebd9:0x67948e;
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
        for (Color c:Color.values()) {
            StringBuilder texto=new StringBuilder("Bajas   ");
            for (Pieza p:t.capturas()) if (p.color==c) texto.append(p.icono());
            bajas[c.ordinal()].setText(texto.toString());
        }
        StringBuilder texto=new StringBuilder();
        int i=0;
        for (Movimiento m:t.movimientos()) {
            if (i%2==0) texto.append(String.format("%3d.  ",i/2+1));
            texto.append(String.format("%-8s",m));
            if (++i%2==0) texto.append("\n");
        }
        historial.setText(texto.toString());
        historial.setCaretPosition(texto.length());
        relojes(partida);
    }

    public void relojes(Partida p) {
        for (Color c:Color.values()) {
            long s=(p.restante(c)+999)/1000;
            JLabel l=relojes[c.ordinal()];
            String reloj=s==0 && p.tablero.estado()!=EstadoPartida.TIEMPO &&
                    p.tablero.estado()!=EstadoPartida.EMPATE_TIEMPO?"∞":String.format("%02d:%02d",s/60,s%60);
            l.setText(reloj+"   "+(c==Color.BLANCAS?"B":"N")+" · "+p.nombre(c));
            l.setForeground(c==p.tablero.turno()?MENTA:TEXTO);
        }
    }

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
        JTextArea lista=new JTextArea(12,26);
        lista.setEditable(false);
        puntos.entrySet().stream().sorted(Map.Entry.<String,Integer>comparingByValue().reversed())
                .forEach(e->lista.append(e.getValue()+"    "+e.getKey()+"\n"));
        if (puntos.isEmpty()) lista.setText("Sin jugadores registrados");
        JOptionPane.showMessageDialog(this,new JScrollPane(lista),"Victorias",JOptionPane.PLAIN_MESSAGE);
    }

    public void sonido(int tipo) {
        if (!audio.isSelected()) return;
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
