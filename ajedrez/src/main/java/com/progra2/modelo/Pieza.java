package com.progra2.modelo;

// Cada objeto representa una pieza del tablero.
public class Pieza {
    private String tipo;
    private String pokemon;
    private boolean blanca;

    public Pieza(String tipo, boolean blanca) {
        this.tipo = tipo;
        this.blanca = blanca;

        switch (tipo) {
            case "Rey": pokemon = "Mewtwo"; break;
            case "Reina": pokemon = "Mew"; break;
            case "Torre": pokemon = "Snorlax"; break;
            case "Alfil": pokemon = "Alakazam"; break;
            case "Caballo": pokemon = "Rapidash"; break;
            default: pokemon = "Pikachu"; break;
        }
    }

    public String getTipo() { return tipo; }
    public String getPokemon() { return pokemon; }
    public boolean esBlanca() { return blanca; }
}
