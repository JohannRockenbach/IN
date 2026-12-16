package edu.unam.modelo;

import java.util.Locale;
import java.util.Set;

/**
 * Formato global de escritura para los textos ingresados por el usuario.
 * Normaliza espacios, pasa a minúsculas y capitaliza cada palabra, respetando
 * conectores habituales en español (por ejemplo "mariBeL" -> "Maribel",
 * "cien AÑOS de soledad" -> "Cien Años de Soledad").
 */
public final class FormatoTexto {

    private static final Set<String> PALABRAS_MENORES = Set.of(
            "de", "del", "la", "las", "los", "y", "e", "o", "u", "a", "en",
            "con", "por", "para", "sin", "al");

    private FormatoTexto() {
    }

    public static String formatear(String valor) {
        if (valor == null) {
            return "";
        }
        String limpio = valor.trim().replaceAll("\\s+", " ");
        if (limpio.isEmpty()) {
            return "";
        }
        String[] palabras = limpio.toLowerCase(Locale.ROOT).split(" ");
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < palabras.length; i++) {
            String palabra = palabras[i];
            if (i > 0 && i < palabras.length - 1 && PALABRAS_MENORES.contains(palabra)) {
                resultado.append(palabra);
            } else {
                resultado.append(capitalizarPalabra(palabra));
            }
            if (i < palabras.length - 1) {
                resultado.append(' ');
            }
        }
        return resultado.toString();
    }

    private static String capitalizarPalabra(String palabra) {
        StringBuilder resultado = new StringBuilder();
        boolean inicioPalabra = true;
        for (char caracter : palabra.toCharArray()) {
            if (Character.isLetter(caracter)) {
                resultado.append(inicioPalabra ? Character.toUpperCase(caracter) : caracter);
                inicioPalabra = false;
            } else {
                resultado.append(caracter);
                inicioPalabra = caracter == '-' || caracter == '\'';
            }
        }
        return resultado.toString();
    }
}
