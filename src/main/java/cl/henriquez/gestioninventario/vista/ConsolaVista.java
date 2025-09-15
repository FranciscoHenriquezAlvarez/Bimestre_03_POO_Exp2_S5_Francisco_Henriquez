package cl.henriquez.gestioninventario.vista;

import cl.henriquez.gestioninventario.modelo.Movimiento;
import cl.henriquez.gestioninventario.modelo.Producto;
import java.time.format.DateTimeFormatter; // ACTUALIZACIÓN
import java.util.List;

public class ConsolaVista {

    public static void print(String msg) {
        System.out.println(msg);
    }

    public static void titulo(String msg) {
        System.out.println("\n=== " + msg + " ===");
    }

    public static void mostrarProducto(Producto p) {
        if (p == null) {
            System.out.println("Producto no encontrado.");
            return;
        }
        System.out.println(p.obtenerDescripcionDetallada());
    }

    public static void mostrarLista(List<Producto> lista) {
        if (lista == null || lista.isEmpty()) {
            System.out.println("Sin resultados.");
            return;
        }
        System.out.println("\nProductos encontrados (" + lista.size() + "):");
        for (Producto p : lista) {
            System.out.println(p.obtenerDescripcionDetallada());
            System.out.println("--------------------------------");
        }
    }

    public static void mostrarInforme(String informe) {
        System.out.println(informe);
    }
    
    // ===== ACTUALIZACIÓN: imprime en consola la lista de movimientos recibida (o "Sin movimientos." si viene vacía). =====
    public static void mostrarMovimientos(List<Movimiento> movs) { // ACTUALIZACIÓN
        if (movs == null || movs.isEmpty()) {
            System.out.println("Sin movimientos.");
            return;
        }
        var fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        System.out.println("\n--- MOVIMIENTOS (" + movs.size() + ") ---");
        for (var m : movs) {
            System.out.printf("%s | %s | %s | cant=%d | %d -> %d%n",
                    m.getFechaHora().format(fmt),
                    m.getCodigoProducto(),
                    m.getTipo(),
                    m.getCantidad(),
                    m.getStockAntes(),
                    m.getStockDespues());
        }
    }
}
