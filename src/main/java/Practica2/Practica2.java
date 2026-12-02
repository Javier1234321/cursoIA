package Practica2;

import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import Practica2Avance4.ArbolDecision;
import Practica2Avance3.Vectorizador;

public class Practica2 {

    private static final Path DIRECTORIO = Paths.get(
            "src", "main", "java", "Practica2"
    ).toAbsolutePath().normalize();

    public static void main(String[] args) {

        // ==========================================
        // FASE 1: ENTRENAMIENTO DEL ARBOL DE IDIOMAS
        // ==========================================
        List<double[]> datosLenguaje = new ArrayList<>();
        List<String> etiquetasLenguaje = new ArrayList<>();

        System.out.println("Cargando textos para el Arbol de Decision...");

        // CORREGIDO: "espannol" con doble 'n'
        cargarDatosLenguaje("espannol", "Español", datosLenguaje, etiquetasLenguaje);
        cargarDatosLenguaje("frances", "Frances", datosLenguaje, etiquetasLenguaje);
        cargarDatosLenguaje("ingles", "Ingles", datosLenguaje, etiquetasLenguaje);

        if (datosLenguaje.isEmpty()) {
            System.out.println("ERROR CRÍTICO: No se cargó ningún texto. Revisa la ruta y los nombres.");
            return;
        }

        ArbolDecision arbolLenguaje = new ArbolDecision();
        arbolLenguaje.entrenar(datosLenguaje.toArray(new double[0][]), etiquetasLenguaje.toArray(new String[0]));
        System.out.println("Arbol de Decision entrenado con " + datosLenguaje.size() + " párrafos.");

        // ==========================================
        // FASE 2: ENTRENAMIENTO DE LOS 6 CUANTIZADORES
        // ==========================================
        System.out.println("\nEntrenando cuantizadores LBG...");

        // ESPAÑOL (CORREGIDO: espannol_01.txt, etc.)
        CuantizadorLBG autorEsp1 = entrenarAutor("espannol_01.txt", "espannol_02.txt");
        CuantizadorLBG autorEsp2 = entrenarAutor("espannol_03.txt");

        // FRANCES
        CuantizadorLBG autorFra1 = entrenarAutor("frances_01.txt", "frances_02.txt");
        CuantizadorLBG autorFra2 = entrenarAutor("frances_03.txt");

        // INGLES
        CuantizadorLBG autorIng1 = entrenarAutor("ingles_01.txt", "ingles_02.txt");
        CuantizadorLBG autorIng2 = entrenarAutor("ingles_03.txt");

        System.out.println("Los 6 cuantizadores fueron entrenados.");

        // ==========================================
        // FASE 3: TEXTO EXTERNO DE PRUEBA
        // ==========================================
        String archivoPrueba = "texto_prueba.txt";
        System.out.println("\n=== EVALUACION DEL TEXTO EXTERNO: " + archivoPrueba + " ===");

        String textoPrueba = leerArchivo(archivoPrueba);
        if (textoPrueba == null || textoPrueba.trim().isEmpty()) {
            System.out.println("ERROR: No se pudo leer el texto de prueba (asegúrate de que exista).");
            return;
        }

        // ==========================================
        // 1. IDENTIFICAR EL IDIOMA (Votación por Párrafos)
        // ==========================================
        String[] parrafosPrueba = textoPrueba.split("\\n+");
        Map<String, Integer> votosLenguaje = new HashMap<>();

        for (String parrafo : parrafosPrueba) {
            if (parrafo.trim().length() > 50) {
                double[] vectorP = Vectorizador.vectorizar(parrafo);
                String idiomaP = arbolLenguaje.predecir(vectorP);
                votosLenguaje.put(idiomaP, votosLenguaje.getOrDefault(idiomaP, 0) + 1);
            }
        }

        // Si el texto de prueba es muy corto, evaluamos el texto completo como respaldo
        if (votosLenguaje.isEmpty()) {
            double[] vectorTodo = Vectorizador.vectorizar(textoPrueba);
            String idiomaTodo = arbolLenguaje.predecir(vectorTodo);
            votosLenguaje.put(idiomaTodo, 1);
        }

        String lenguajePredicho = Collections.max(votosLenguaje.entrySet(), Map.Entry.comparingByValue()).getKey();
        System.out.println("\nLenguaje identificado por votación: " + lenguajePredicho);

        // ==========================================
        // 2. IDENTIFICAR EL AUTOR
        // ==========================================
        CuantizadorLBG cuantizadorAutor1;
        CuantizadorLBG cuantizadorAutor2;

        switch (lenguajePredicho) {
            case "Español":
                cuantizadorAutor1 = autorEsp1;
                cuantizadorAutor2 = autorEsp2;
                break;
            case "Frances":
                cuantizadorAutor1 = autorFra1;
                cuantizadorAutor2 = autorFra2;
                break;
            case "Ingles":
                cuantizadorAutor1 = autorIng1;
                cuantizadorAutor2 = autorIng2;
                break;
            default:
                System.out.println("No se pudo identificar el idioma.");
                return;
        }

        double distorsionAutor1 = calcularDistorsionTexto(textoPrueba, cuantizadorAutor1);
        double distorsionAutor2 = calcularDistorsionTexto(textoPrueba, cuantizadorAutor2);

        System.out.println("\n=== RESULTADOS DE AUTORIA ===");
        System.out.println("Distorsion Autor 1 (Textos 01 y 02): " + distorsionAutor1);
        System.out.println("Distorsion Autor 2 (Texto 03): " + distorsionAutor2);

        if (distorsionAutor1 < distorsionAutor2) {
            System.out.println("\n-> El texto pertenece al AUTOR 1.");
        } else if (distorsionAutor2 < distorsionAutor1) {
            System.out.println("\n-> El texto pertenece al AUTOR 2.");
        } else {
            System.out.println("\n-> No fue posible determinar el autor (empate técnico).");
        }
    }

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================

    private static void cargarDatosLenguaje(String prefijo, String etiqueta, List<double[]> X, List<String> Y) {
        for (int i = 1; i <= 3; i++) {
            String archivo = prefijo + "_0" + i + ".txt";
            try {
                String texto = leerArchivo(archivo);
                if (texto == null || texto.trim().isEmpty()) continue;

                // Dividimos el texto en párrafos para tener más datos de entrenamiento
                String[] parrafos = texto.split("\\n+");

                for (String parrafo : parrafos) {
                    if (parrafo.trim().length() > 50) { // Ignorar párrafos muy cortos
                        X.add(Vectorizador.vectorizar(parrafo));
                        Y.add(etiqueta);
                    }
                }
                System.out.println("Procesado: " + archivo);

            } catch (Exception e) {
                System.out.println("Error leyendo: " + archivo);
            }
        }
    }

    private static CuantizadorLBG entrenarAutor(String... archivos) {
        List<double[]> vectoresOraciones = new ArrayList<>();
        for (String archivo : archivos) {
            try {
                String texto = leerArchivo(archivo);
                if (texto == null || texto.trim().isEmpty()) continue;

                String[] oraciones = texto.split("[.!?]+");
                for (String oracion : oraciones) {
                    if (oracion.trim().length() > 10) {
                        vectoresOraciones.add(VectorizadorEstilo.vectorizarOracion(oracion));
                    }
                }
            } catch (Exception e) {
                System.out.println("Error entrenando con: " + archivo);
            }
        }

        // Protección en caso de que no se lean datos
        if (vectoresOraciones.isEmpty()) {
            vectoresOraciones.add(new double[]{0.5, 0.5, 0.5});
        }

        return new CuantizadorLBG(16, vectoresOraciones.toArray(new double[0][]));
    }

    private static double calcularDistorsionTexto(String texto, CuantizadorLBG cuantizador) {
        String[] oraciones = texto.split("[.!?]+");
        double distorsionTotal = 0;
        int contador = 0;

        for (String oracion : oraciones) {
            if (oracion.trim().length() > 10) {
                double[] vector = VectorizadorEstilo.vectorizarOracion(oracion);
                distorsionTotal += cuantizador.distorsion(vector);
                contador++;
            }
        }
        return contador > 0 ? distorsionTotal / contador : Double.MAX_VALUE;
    }

    private static String leerArchivo(String nombreArchivo) {
        Path ruta = DIRECTORIO.resolve(nombreArchivo);
        try {
            if (!Files.exists(ruta)) {
                System.out.println("NO EXISTE: " + ruta);
                return null;
            }
            return Files.readString(ruta);
        } catch (Exception e) {
            System.out.println("ERROR AL LEER: " + ruta);
            return null;
        }
    }
}