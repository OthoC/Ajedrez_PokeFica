package com.progra2.vista.tablero;

import com.progra2.modelo.piezas.Pieza;
import java.awt.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import java.awt.geom.*;
import javax.swing.Icon;

// Silueta escalable con borde y sombra, a partir del glifo de ajedrez local.
public final class Ficha implements Icon {
    private final Pieza pieza;
    private static final Map<String,Optional<Image>> imagenes=new HashMap<>();
    private static Optional<Image> cargar(String nombre) {
        Path ruta=Path.of(System.getProperty("pokefica.datos",
                Path.of(System.getProperty("user.home"),".pokefica").toString()),"piezas",nombre);
        if (Files.isRegularFile(ruta)) {
            try { return Optional.ofNullable(ImageIO.read(ruta.toFile())); }
            catch (IOException ignored) { /* Conservar la silueta si el archivo está dañado. */ }
        }
        return Optional.empty();
    }
    private static final Font FUENTE=buscarFuente();
    private static Font buscarFuente() {
        for (Font f:GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts())
            if (f.getFamily().equals("DejaVu Sans") && f.canDisplay('♚') && f.canDisplay('♟')) return f.deriveFont(80f);
        for (Font f:GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts())
            if (f.canDisplay('♚') && f.canDisplay('♟')) return f.deriveFont(80f);
        return new Font("SansSerif",Font.BOLD,80);
    }
    public Ficha(Pieza pieza) { this.pieza=pieza; }
    public int getIconWidth() { return 32; }
    public int getIconHeight() { return 32; }
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D a=(Graphics2D)g.create();
        a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        String nombre=(pieza.esBlanca()?"blancas-":"negras-")+pieza.getTipo()+".png";
        Optional<Image> imagen=imagenes.computeIfAbsent(nombre,Ficha::cargar);
        if (imagen.isPresent()) {
            Image png=imagen.get();
            double factor=.82*Math.min(c.getWidth(),c.getHeight())/Math.max(png.getWidth(null),png.getHeight(null));
            int w=(int)(png.getWidth(null)*factor), h=(int)(png.getHeight(null)*factor);
            a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            a.drawImage(png,(c.getWidth()-w)/2,(c.getHeight()-h)/2,w,h,null);
            a.dispose();
            return;
        }
        String texto=FUENTE.canDisplay('♚')?pieza.icono():pieza.getTipo().substring(0,2);
        Shape forma=FUENTE.createGlyphVector(a.getFontRenderContext(),texto).getOutline();
        Rectangle2D r=forma.getBounds2D();
        double escala=.68*Math.min(c.getWidth(),c.getHeight())/Math.max(r.getWidth(),r.getHeight());
        a.translate(c.getWidth()/2.,c.getHeight()/2.);
        a.scale(escala,escala);
        a.translate(-r.getCenterX(),-r.getCenterY());
        a.setStroke(new BasicStroke(3f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        a.setColor(new Color(0x273649));
        a.draw(forma);
        a.translate(0,2);
        a.draw(forma);
        a.translate(0,-2);
        a.setColor(pieza.esBlanca()?new Color(0xfff9e5):new Color(0x243248));
        a.fill(forma);
        a.dispose();
    }
}
