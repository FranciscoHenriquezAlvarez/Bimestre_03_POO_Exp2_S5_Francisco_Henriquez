package cl.henriquez.gestioninventario.util;

public class CsvUtils { // ACTUALIZACIÓN

    private CsvUtils() {
    }

    public static String limpiarTextoParaCSV(String s) { // ACTUALIZACIÓN
        if (s == null) return ""; // ACTUALIZACIÓN
        return s.replace("\n", " ") // ACTUALIZACIÓN
                .replace("\r", " ") // ACTUALIZACIÓN
                .replace(";", " ") // ACTUALIZACIÓN
                .trim(); // ACTUALIZACIÓN
    }

}
