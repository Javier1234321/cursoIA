package Practica2Avance3;

import java.text.Normalizer;

public class Vectorizador {

    public static final int DIM = 29; // Dimensión aumentada

    public static double[] vectorizar(String texto) {
        double[] v = new double[DIM];

        String norm = Normalizer.normalize(texto, Normalizer.Form.NFD);

        int letras = 0, mayus = 0, punt = 0, total = 0, acentos = 0;
        for (int i = 0; i < norm.length(); i++) {
            char c = norm.charAt(i);
            total++;

            if (c >= 'a' && c <= 'z')      { v[c - 'a']++; letras++; }
            else if (c >= 'A' && c <= 'Z') { v[c - 'A']++; letras++; mayus++; }
            else if (esPuntuacion(c))      punt++;
                // Detecta acentos (marcas diacríticas Unicode)
            else if (c >= '\u0300' && c <= '\u036f') acentos++;
        }

        if (letras > 0) for (int i = 0; i < 26; i++) v[i] /= letras;
        v[26] = letras > 0 ? (double) mayus / letras : 0;
        v[27] = total  > 0 ? (double) punt  / total  : 0;
        v[28] = letras > 0 ? (double) acentos / letras : 0; // Densidad de acentos

        return v;
    }

    private static boolean esPuntuacion(char c) {
        return ",.;:!?¿¡\"'()[]{}«»-—…".indexOf(c) >= 0;
    }
}