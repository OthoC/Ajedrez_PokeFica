package com.progra2.vista;

import com.progra2.modelo.Pieza;
import com.progra2.modelo.Tablero;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class VentanaAjedrez extends JFrame implements ActionListener {
    private Tablero tablero;
    private JButton[][] botones;
    private JButton reiniciar;
    private JLabel turno;
    private JLabel mensaje;
    private int filaSeleccionada = -1;
    private int columnaSeleccionada = -1;

    public VentanaAjedrez() {
        tablero = new Tablero();
        botones = new JButton[8][8];
        setTitle("Ajedrez PokeFica - Etapa 2");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel cabecera = new JPanel(new GridLayout(3, 1));
        JLabel titulo = new JLabel("AJEDREZ POKEFICA", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        turno = new JLabel("", SwingConstants.CENTER);
        cabecera.add(titulo);
        cabecera.add(turno);
        cabecera.add(new JLabel("Dos jugadores locales | Selecciona una pieza y su destino",
                SwingConstants.CENTER));
        add(cabecera, BorderLayout.NORTH);

        JPanel cuadricula = new JPanel(new GridLayout(8, 8));
        cuadricula.setPreferredSize(new Dimension(800, 560));
        for (int fila = 0; fila < 8; fila++) {
            for (int columna = 0; columna < 8; columna++) {
                JButton boton = new JButton();
                boton.setFont(new Font("SansSerif", Font.BOLD, 12));
                boton.setOpaque(true);
                boton.setFocusPainted(false);
                boton.addActionListener(this);
                botones[fila][columna] = boton;
                cuadricula.add(boton);
            }
        }
        add(cuadricula, BorderLayout.CENTER);

        JPanel pie = new JPanel(new GridLayout(3, 1, 0, 4));
        mensaje = new JLabel("", SwingConstants.CENTER);
        pie.add(mensaje);
        pie.add(new JLabel("Etapa 2: jaque, mate y ahogado | Pendientes: enroque, captura al paso y otras tablas.",
                SwingConstants.CENTER));
        reiniciar = new JButton("Reiniciar partida");
        reiniciar.addActionListener(this);
        pie.add(reiniciar);
        add(pie, BorderLayout.SOUTH);
        actualizar();
        pack();
        setMinimumSize(new Dimension(760, 660));
        setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == reiniciar) {
            int respuesta = JOptionPane.showConfirmDialog(this, "¿Reiniciar la partida?",
                    "Nueva partida", JOptionPane.YES_NO_OPTION);
            if (respuesta == JOptionPane.YES_OPTION) {
                tablero.reiniciar();
                filaSeleccionada = -1;
                columnaSeleccionada = -1;
                actualizar();
            }
            return;
        }
        for (int fila = 0; fila < 8; fila++) {
            for (int columna = 0; columna < 8; columna++) {
                if (evento.getSource() == botones[fila][columna]) {
                    seleccionar(fila, columna);
                    return;
                }
            }
        }
    }

    private void seleccionar(int fila, int columna) {
        if (tablero.estaTerminada()) return;
        Pieza pieza = tablero.getPieza(fila, columna);
        if (fila == filaSeleccionada && columna == columnaSeleccionada) {
            filaSeleccionada = -1;
            columnaSeleccionada = -1;
            actualizar();
        } else if (pieza != null && pieza.esBlanca() == tablero.esTurnoBlancas()) {
            filaSeleccionada = fila;
            columnaSeleccionada = columna;
            actualizar();
            mensaje.setText(pieza.getPokemon() + " (" + pieza.getTipo() + "): elige un destino resaltado.");
        } else if (filaSeleccionada != -1) {
            if (tablero.mover(filaSeleccionada, columnaSeleccionada, fila, columna)) {
                filaSeleccionada = -1;
                columnaSeleccionada = -1;
            }
            actualizar();
        } else {
            mensaje.setText("Selecciona una pieza del equipo que tiene el turno.");
        }
    }

    private void actualizar() {
        turno.setText(tablero.esTurnoBlancas() ? "Turno: BLANCAS (azul)" : "Turno: NEGRAS (rojo)");
        boolean jaqueBlancas = tablero.estaEnJaque(true);
        boolean jaqueNegras = tablero.estaEnJaque(false);
        if (tablero.estaTerminada()) {
            turno.setText("PARTIDA TERMINADA");
        } else if (jaqueBlancas || jaqueNegras) {
            turno.setText(turno.getText() + " - ¡JAQUE!");
        }
        mensaje.setText(tablero.getMensaje());
        for (int fila = 0; fila < 8; fila++) {
            for (int columna = 0; columna < 8; columna++) {
                JButton boton = botones[fila][columna];
                boton.setEnabled(!tablero.estaTerminada());
                Pieza pieza = tablero.getPieza(fila, columna);
                Color fondo = (fila + columna) % 2 == 0
                        ? new Color(240, 235, 219) : new Color(159, 183, 166);
                boton.setBackground(fondo);
                boton.setBorder(BorderFactory.createLineBorder(fondo, 3));
                String coordenada = "" + (char) ('a' + columna) + (8 - fila);
                if (pieza == null) {
                    boton.setText("");
                    boton.setToolTipText(coordenada + ": vacia");
                } else {
                    String equipo = pieza.esBlanca() ? "B" : "N";
                    boton.setText("<html><center>" + pieza.getPokemon()
                            + "<br>" + pieza.getTipo() + " · " + equipo + "</center></html>");
                    boton.setForeground(pieza.esBlanca() ? new Color(20, 56, 130) : new Color(135, 25, 35));
                    boton.setToolTipText(coordenada + ": " + pieza.getPokemon() + " / "
                            + pieza.getTipo() + (pieza.esBlanca() ? " blanca" : " negra"));
                }
                boton.getAccessibleContext().setAccessibleName(boton.getToolTipText());
                if (filaSeleccionada != -1
                        && tablero.puedeMover(filaSeleccionada, columnaSeleccionada, fila, columna)) {
                    boton.setBorder(BorderFactory.createLineBorder(new Color(36, 115, 70), 4));
                }
                if (fila == filaSeleccionada && columna == columnaSeleccionada) {
                    boton.setBorder(BorderFactory.createLineBorder(new Color(220, 145, 0), 4));
                }
                if (pieza != null && pieza.getTipo().equals("Rey")
                        && (pieza.esBlanca() ? jaqueBlancas : jaqueNegras)) {
                    boton.setBackground(new Color(245, 165, 150));
                }
            }
        }
    }
}
