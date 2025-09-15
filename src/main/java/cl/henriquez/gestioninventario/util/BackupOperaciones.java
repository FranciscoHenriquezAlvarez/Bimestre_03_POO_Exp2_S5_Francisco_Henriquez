package cl.henriquez.gestioninventario.util; 

import java.io.IOException;                    
import java.nio.charset.StandardCharsets;      
import java.nio.file.*;                        
import java.time.LocalDateTime;                
import java.time.format.DateTimeFormatter;     

// ACTUALIZACIÓN: util de respaldo/backup CSV
public final class BackupOperaciones { // ACTUALIZACIÓN
    private static final Path DIR = Paths.get("logs"); // ACTUALIZACIÓN
    private static final Path FILE = DIR.resolve("operaciones.log"); // ACTUALIZACIÓN
    private static final DateTimeFormatter TS =                              
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // ACTUALIZACIÓN
    private static final String CABECERA = "fecha;accion;detalle;resultado"; // ACTUALIZACIÓN

    private BackupOperaciones() {} // ACTUALIZACIÓN

    public static void log(String accion, String detalle, String resultado) { // ACTUALIZACIÓN
        try {
            Files.createDirectories(DIR); // ACTUALIZACIÓN
            
             if (Files.notExists(FILE) || Files.size(FILE) == 0L) { // ACTUALIZACIÓN
                Files.writeString( // ACTUALIZACIÓN
                        FILE, CABECERA + System.lineSeparator(),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND
                );
            }
            
            String cleanDetalle   = limpiar(detalle); // ACTUALIZACIÓN
            String cleanResultado = limpiar(resultado); // ACTUALIZACIÓN
            String cleanAccion = limpiar(accion); // ACTUALIZACIÓN
            String linea = String.format("%s;%s;%s;%s%n",
                    LocalDateTime.now().format(TS), cleanAccion, cleanDetalle, cleanResultado); // ACTUALIZACIÓN
            Files.writeString(FILE, linea, StandardCharsets.UTF_8,            
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND); // ACTUALIZACIÓN
        } catch (IOException ignored) { /* no romper el flujo de la app */ } // ACTUALIZACIÓN
    }

    // ACTUALIZACIÓN: registra en el log y retorna el mismo mensaje
    public static String logAndReturn(String accion, String detalle, String resultado) { // ACTUALIZACIÓN
        log(accion, detalle, resultado); // ACTUALIZACIÓN
        return resultado; // ACTUALIZACIÓN
    }

    // ACTUALIZACIÓN: limpia y normaliza texto para CSV
    private static String limpiar(String s) { // ACTUALIZACIÓN
        if (s == null) return ""; // ACTUALIZACIÓN
        return s.replace("\n", " ") // ACTUALIZACIÓN
                .replace("\r", " ") // ACTUALIZACIÓN
                .replace(";", "|") // ACTUALIZACIÓN
                .trim(); // ACTUALIZACIÓN
    }
}
