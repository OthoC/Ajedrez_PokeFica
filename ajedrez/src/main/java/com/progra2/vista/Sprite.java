package com.progra2.vista;

import java.awt.*;
import com.progra2.modelo.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

final class Sprite {
    static final Sprite PIKACHU=new Sprite("pikachu",36);
    static final Sprite MEWTWO=new Sprite("mewtwo",33);
    private final int escalaBase;

    static Sprite de(Pieza pieza) {
        Sprite sprite=pieza instanceof Peon ? PIKACHU : pieza instanceof Rey ? MEWTWO : null;
        return sprite!=null && sprite.disponible() ? sprite : null;
    }

    private record Hoja(BufferedImage imagen, int ancho, int alto, int[] tiempos, int total) {}
    private final Map<String,Hoja> hojas=new HashMap<>();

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
                if (!Set.of("Idle","Hop","Walk","Attack","Hurt","Pose").contains(nombre)) continue;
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
                    hojas.put(nombre,new Hoja(imagen,ancho,alto,tiempos,total));
                }
            }
        } catch (Exception error) {
            hojas.clear();
            System.err.println(carpeta+" no disponible. "+error);
        }
    }
    boolean disponible() { return hojas.size()==6; }
    private static int numero(Element e,String campo) {
        return Integer.parseInt(e.getElementsByTagName(campo).item(0).getTextContent());
    }

    void pintar(Graphics2D g,String accion,double ciclo,int fila,int x,int y,int lado) {
        Hoja hoja=hojas.get(accion);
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
