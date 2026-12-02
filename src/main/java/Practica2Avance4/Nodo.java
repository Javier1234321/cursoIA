package Practica2Avance4;

public class Nodo {
    public String clasePredicha;
    public int indiceAtributo;
    public double umbral;
    public Nodo izquierda;
    public Nodo derecha;

    public boolean esHoja() {
        return clasePredicha != null;
    }
}