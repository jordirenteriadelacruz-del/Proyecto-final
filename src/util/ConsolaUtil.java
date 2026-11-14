package util;

import java.util.Scanner;

/** Lectura segura del teclado: si el usuario escribe algo inválido, se vuelve a preguntar. */
public final class ConsolaUtil {
    private static final Scanner ENTRADA = new Scanner(System.in);

    private ConsolaUtil() { }   // clase de utilidad: no se instancia

    public static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return ENTRADA.nextLine().trim();
    }

    public static int leerEntero(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Valor invalido: escriba un numero entero.");
            }
        }
    }

    /** Acepta coma o punto decimal (4,5 o 4.5). */
    public static double leerDecimal(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje).replace(',', '.');
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                System.out.println("Valor invalido: escriba un numero (ejemplo 3.5).");
            }
        }
    }

    public static void pausar() {
        leerTexto("\nPresione ENTER para continuar...");
    }
}