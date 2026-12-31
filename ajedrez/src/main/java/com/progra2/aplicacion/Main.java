package com.progra2.aplicacion;

import com.progra2.vista.VentanaAjedrez;
import java.awt.Dimension;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame marco = new JFrame("PokeFica · Ajedrez");
            marco.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            marco.setContentPane(new VentanaAjedrez());
            marco.setMinimumSize(new Dimension(790,590));
            marco.setSize(1010,720);
            marco.setLocationRelativeTo(null);
            marco.setVisible(true);
        });
    }
}
