package com.progra2.vista.animaciones;

import java.awt.*;
import com.progra2.modelo.piezas.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

public final class Sprite {
    private static final String[] ACCIONES={"Idle","Hop","Walk","Attack","Hurt","Pose"};
    public static final Sprite PIKACHU=new Sprite("pikachu",36);
    public static final Sprite MEWTWO=new Sprite("mewtwo",38);
    public static final Sprite MEW=new Sprite("mew",37);
    public static final Sprite ALAKAZAM=new Sprite("alakazam",35);
    public static final Sprite SNORLAX=new Sprite("snorlax",38);
    public static final Sprite RAPIDASH=new Sprite("rapidash",41);
    private final int escalaBase;

    public static Sprite de(Pieza pieza) {
        Sprite sprite=null;
        if (pieza instanceof Peon) sprite=PIKACHU;
        else if (pieza instanceof Rey) sprite=MEWTWO;
        else if (pieza instanceof Reina) sprite=MEW;
        else if (pieza instanceof Alfil) sprite=ALAKAZAM;
        else if (pieza instanceof Torre) sprite=SNORLAX;
        else if (pieza instanceof Caballo) sprite=RAPIDASH;
        return sprite!=null && sprite.disponible() ? sprite : null;
    }

    private record Hoja(BufferedImage imagen, int ancho, int alto, int[] tiempos, int total) {}
    private final Hoja[] hojas=new Hoja[ACCIONES.length];

    private static int indice(String accion) {
        for (int i=0;i<ACCIONES.length;i++) {
            if (ACCIONES[i].equals(accion)) return i;
        }
        return -1;
    }

    private Sprite(String carpeta,int escalaBase) {
        this.escalaBase=escalaBase;
        String ruta="/"+carpeta+"/";
        try (InputStream xml=Sprite.class.getResourceAsStream(ruta+"AnimData.xml")) {
            var fabrica=DocumentBuilderFactory.newInstance();
            fabrica.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
            var lista=fabrica.newDocumentBuilder().parse(xml).getElementsByTagName("Anim");
            for (int i=0;i<lista.getLength();i++) {
                Element e=(Element)lista.item(i);
                String nombre=e.getElementsByTagName("Name").item(0).getTextContent();
                int posicion=indice(nombre);
                if (posicion<0) continue;
                int ancho=numero(e,"FrameWidth"), alto=numero(e,"FrameHeight");
                NodeList duraciones=e.getElementsByTagName("Duration");
                int[] tiempos=new int[duraciones.getLength()];
                int total=0;
                for (int j=0;j<tiempos.length;j++) {
                    total+=Integer.parseInt(duraciones.item(j).getTextContent());
                    tiempos[j]=total;
                }
                try (InputStream png=Sprite.class.getResourceAsStream(ruta+nombre+"-Anim.png")) {
                    BufferedImage imagen=ImageIO.read(png);
                    if (imagen.getWidth()!=ancho*tiempos.length || imagen.getHeight()!=alto*8)
                        throw new IOException("Dimensiones incorrectas en "+nombre);
                    hojas[posicion]=new Hoja(imagen,ancho,alto,tiempos,total);
                }
            }
            // Si no hay pose de victoria, celebra con el salto de la pieza.
            if (hojas[indice("Pose")]==null) hojas[indice("Pose")]=hojas[indice("Hop")];
        } catch (Exception error) {
            for (int i=0;i<hojas.length;i++) hojas[i]=null;
            System.err.println(carpeta+" no disponible. "+error);
        }
    }
    public boolean disponible() {
        for (Hoja hoja:hojas) if (hoja==null) return false;
        return true;
    }
    private static int numero(Element e,String campo) {
        return Integer.parseInt(e.getElementsByTagName(campo).item(0).getTextContent());
    }

    public void pintar(Graphics2D g,String accion,double ciclo,int fila,int x,int y,int lado) {
        Hoja hoja=hojas[indice(accion)];
        // De perfil se distinguen mejor las patas y la crin.
        if (this==RAPIDASH && accion.equals("Idle")) fila=fila==4 ? 3 : 7;
        int columna=0;
        double instante=(ciclo-Math.floor(ciclo))*hoja.total;
        while (columna<hoja.tiempos.length-1 && instante>=hoja.tiempos[columna]) columna++;
        int u=columna*hoja.ancho, v=fila*hoja.alto;
        double escala=(double)lado/escalaBase;
        int w=(int)Math.round(hoja.ancho*escala), h=(int)Math.round(hoja.alto*escala);
        int base=y+lado/5;
        int izquierda=x-w/2, arriba=base+lado/16-h/2;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(hoja.imagen,izquierda,arriba,izquierda+w,arriba+h,u,v,u+hoja.ancho,v+hoja.alto,null);
    }
}
