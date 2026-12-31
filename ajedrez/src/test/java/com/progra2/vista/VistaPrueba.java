package com.progra2.vista;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.swing.*;

public class VistaPrueba {
    static AbstractButton buscar(Container padre,String nombre) {
        for (Component c:padre.getComponents()) {
            if (c instanceof AbstractButton b && (nombre.equals(b.getText()) ||
                    nombre.equals(b.getAccessibleContext().getAccessibleName()))) return b;
            if (c instanceof Container contenedor) {
                AbstractButton resultado=buscar(contenedor,nombre);
                if (resultado!=null) return resultado;
            }
        }
        return null;
    }
    static void distribuir(Container padre) {
        padre.doLayout();
        for (Component c:padre.getComponents()) if (c instanceof Container hijo) distribuir(hijo);
    }
    public static void main(String[] args) throws Exception {
        Path carpeta=Files.createTempDirectory("pokefica");
        System.setProperty("pokefica.datos",carpeta.toString());
        try {
            SwingUtilities.invokeAndWait(()->{
                if (!Sprite.PIKACHU.disponible() || !Sprite.MEWTWO.disponible()) throw new AssertionError("Faltan animaciones");
                VentanaAjedrez vista=new VentanaAjedrez();
                vista.setSize(1010,720);
                buscar(vista,"Iniciar partida").doClick();
                buscar(vista,"Sonido").doClick();
                distribuir(vista);
                buscar(vista,"e2 · Peon · Pikachu").doClick();
                buscar(vista,"e4").doClick();
                if (buscar(vista,"e4 · Peon · Pikachu").getWidth()<60) throw new AssertionError();
                BufferedImage imagen=new BufferedImage(1010,720,BufferedImage.TYPE_INT_RGB);
                Graphics2D g=imagen.createGraphics();
                vista.printAll(g);
                g.dispose();
                if (args.length>0) try {
                    javax.imageio.ImageIO.write(imagen,"png",new java.io.File(args[0]));
                } catch (java.io.IOException error) { throw new AssertionError(error); }
                buscar(vista,"Deshacer").doClick();
                if (buscar(vista,"e2 · Peon · Pikachu")==null) throw new AssertionError();
            });
            System.out.println("Menú, tablero, e2-e4 y deshacer correctos.");
        } finally {
            Files.deleteIfExists(carpeta.resolve("jugadores.properties"));
            Files.deleteIfExists(carpeta);
        }
    }
}
