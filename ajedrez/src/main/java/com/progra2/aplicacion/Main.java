package com.progra2.aplicacion;

import com.progra2.vista.VentanaAjedrez;

public class Main {
    public static void main(String[] args) {
        // Swing necesita crear la ventana en su hilo de interfaz.
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                VentanaAjedrez ventana = new VentanaAjedrez();
                ventana.setVisible(true);
            }
        });
    }
}
