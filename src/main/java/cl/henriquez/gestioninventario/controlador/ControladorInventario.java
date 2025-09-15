package cl.henriquez.gestioninventario.controlador;

import cl.henriquez.gestioninventario.modelo.Inventario;
import cl.henriquez.gestioninventario.modelo.Producto;
import cl.henriquez.gestioninventario.modelo.Movimiento; 
import java.nio.file.Path;
import java.util.List;
import cl.henriquez.gestioninventario.util.BackupOperaciones; // ACTUALIZACIÓN

public class ControladorInventario {

    private final Inventario modelo;

    public ControladorInventario(Inventario modelo) {
        this.modelo = modelo;
    }

    public String crearProducto(Producto p) {
        boolean ok = modelo.agregarProducto(p);
        String res = ok ? "Producto creado." : "No se pudo crear (nulo, código inválido o duplicado)."; // ACTUALIZACIÓN
        String cod = (p == null ? "null" : p.getCodigo()); // ACTUALIZACIÓN
        return BackupOperaciones.logAndReturn("crearProducto", "codigo=" + cod, res); // ACTUALIZACIÓN
    }

    public String eliminarProducto(String codigo) {
        String res = modelo.eliminarProducto(codigo) ? "Producto eliminado." : "Producto no encontrado."; // ACTUALIZACIÓN
        return BackupOperaciones.logAndReturn("eliminarProducto", "codigo=" + codigo, res); // ACTUALIZACIÓN
    }

    public Producto buscarPorCodigo(String codigo) {
        return modelo.buscarProductoPorCodigo(codigo);
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return modelo.buscarProductosPorNombre(nombre);
    }

     // ACTUALIZACIÓN: ahora listar() viene ORDENADO por nombre
    public List<Producto> listar() {
        return modelo.listarProductosOrdenadosPorNombre(); // ACTUALIZACIÓN
    }
    
    public String registrarCompra(String codigo, int cantidad) { // ACTUALIZACIÓN
        try {
            String res = modelo.registrarCompra(codigo, cantidad) ? "Compra registrada." : "No encontrado."; // ACTUALIZACIÓN
            return BackupOperaciones.logAndReturn("registrarCompra", "codigo=" + codigo + ";cantidad=" + cantidad, res); // ACTUALIZACIÓN
        } catch (IllegalArgumentException e) {
            return BackupOperaciones.logAndReturn("registrarCompra", "codigo=" + codigo + ";cantidad=" + cantidad,
                    "Error: " + e.getMessage()); // ACTUALIZACIÓN
        }
    }

    public String registrarVenta(String codigo, int cantidad) { // ACTUALIZACIÓN
        try {
            String res = modelo.registrarVenta(codigo, cantidad) ? "Venta registrada." : "No encontrado."; // ACTUALIZACIÓN
            return BackupOperaciones.logAndReturn("registrarVenta", "codigo=" + codigo + ";cantidad=" + cantidad, res); // ACTUALIZACIÓN
        } catch (IllegalArgumentException e) {
            return BackupOperaciones.logAndReturn("registrarVenta", "codigo=" + codigo + ";cantidad=" + cantidad,
                    "Error: " + e.getMessage()); // ACTUALIZACIÓN
        }
    }

    public String registrarDevolucion(String codigo, int cantidad) { // ACTUALIZACIÓN
        try {
            String res = modelo.registrarDevolucion(codigo, cantidad) ? "Devolución registrada." : "No encontrado."; // ACTUALIZACIÓN
            return BackupOperaciones.logAndReturn("registrarDevolucion", "codigo=" + codigo + ";cantidad=" + cantidad, res); // ACTUALIZACIÓN
        } catch (IllegalArgumentException e) {
            return BackupOperaciones.logAndReturn("registrarDevolucion", "codigo=" + codigo + ";cantidad=" + cantidad,
                    "Error: " + e.getMessage()); // ACTUALIZACIÓN
        }
    }

    public String registrarAjusteManual(String codigo, int nuevoStock) { // ACTUALIZACIÓN opción 7
        try {
            String res = modelo.registrarAjusteManual(codigo, nuevoStock) ? "Ajuste registrado." : "No encontrado."; // ACTUALIZACIÓN
            return BackupOperaciones.logAndReturn("registrarAjusteManual", "codigo=" + codigo + ";nuevoStock=" + nuevoStock, res); // ACTUALIZACIÓN
        } catch (IllegalArgumentException e) {
            return BackupOperaciones.logAndReturn("registrarAjusteManual", "codigo=" + codigo + ";nuevoStock=" + nuevoStock,
                    "Error: " + e.getMessage()); // ACTUALIZACIÓN
        }
    }

    public List<Movimiento> listarMovimientos() { // ACTUALIZACIÓN
        return modelo.listarMovimientos();
    }

    // Actualizaciones
    public String actualizarPrecio(String codigo, double valor) {
        try {
            String res = modelo.actualizarPrecio(codigo, valor) ? "Precio actualizado." : "No encontrado."; // ACTUALIZACIÓN
            return BackupOperaciones.logAndReturn("actualizarPrecio", "codigo=" + codigo + ";valor=" + valor, res); // ACTUALIZACIÓN
        } catch (IllegalArgumentException e) {
            return BackupOperaciones.logAndReturn("actualizarPrecio", "codigo=" + codigo + ";valor=" + valor,
                    "Error: " + e.getMessage()); // ACTUALIZACIÓN
        }
    }

    // ACTUALIZACIÓN: si alguien usa este método, que igual registre movimiento
    @Deprecated // ACTUALIZACIÓN: preferir registrarAjusteManual(...)
    public String actualizarStock(String codigo, int s) { // ACTUALIZACIÓN
        try {
            String res = modelo.registrarAjusteManual(codigo, s)
                    ? "Stock actualizado."
                    : "No encontrado.";
            return BackupOperaciones.logAndReturn("actualizarStock(compat)", "codigo=" + codigo + ";nuevoStock=" + s, res); // ACTUALIZACIÓN
        } catch (IllegalArgumentException e) {
            return BackupOperaciones.logAndReturn("actualizarStock(compat)", "codigo=" + codigo + ";nuevoStock=" + s,
                    "Error: " + e.getMessage()); // ACTUALIZACIÓN
        }
    }

    public String actualizarNombre(String codigo, String n) {
        String res = modelo.actualizarNombre(codigo, n) ? "Nombre actualizado." : "No encontrado."; // ACTUALIZACIÓN
        return BackupOperaciones.logAndReturn("actualizarNombre", "codigo=" + codigo + ";nombre=" + n, res); // ACTUALIZACIÓN
    }

    public String actualizarDescripcion(String codigo, String d) {
        String res = modelo.actualizarDescripcion(codigo, d) ? "Descripción actualizada." : "No encontrado."; // ACTUALIZACIÓN
        return BackupOperaciones.logAndReturn("actualizarDescripcion", "codigo=" + codigo + ";desc=" + d, res); // ACTUALIZACIÓN
    }

    // Reportes / I/O
    public String informe() {
        return modelo.generarInformeComoTexto();
    }

    public String exportarCSV(Path destino) {
        try {
            modelo.exportarCSV(destino);
            return BackupOperaciones.logAndReturn("exportarCSV", "destino=" + destino, "Exportado a " + destino); // ACTUALIZACIÓN
        } catch (Exception e) {
            return BackupOperaciones.logAndReturn("exportarCSV", "destino=" + destino,
                    "Error exportando CSV: " + e.getMessage()); // ACTUALIZACIÓN
        }
    }

    public String importarCSV(Path origen) {
        try {
            var r = modelo.importarCSV(origen);
            String res = String.format("Importación finalizada. Leídas: %d | Nuevas: %d | Actualizadas: %d | Fallidas: %d",
                    r.leidas, r.nuevas, r.actualizadas, r.fallidas); // ACTUALIZACIÓN
            return BackupOperaciones.logAndReturn("importarCSV", "origen=" + origen, res); // ACTUALIZACIÓN
        } catch (Exception e) {
            return BackupOperaciones.logAndReturn("importarCSV", "origen=" + origen,
                    "Error importando CSV: " + e.getMessage()); // ACTUALIZACIÓN
        }
    }
    
    // ===== ACTUALIZACIÓN: expone configuración de umbrales =====
    public String actualizarStockMinimo(String codigo, int min) { // ACTUALIZACIÓN
        try {
            String res = modelo.actualizarStockMinimo(codigo, min) ? "Stock mínimo actualizado." : "No encontrado."; // ACTUALIZACIÓN
            return BackupOperaciones.logAndReturn("actualizarStockMinimo", "codigo=" + codigo + ";min=" + min, res); // ACTUALIZACIÓN
        } catch (IllegalArgumentException e) {
            return BackupOperaciones.logAndReturn("actualizarStockMinimo", "codigo=" + codigo + ";min=" + min,
                    "Error: " + e.getMessage()); // ACTUALIZACIÓN
        }
    }

    public String actualizarCapacidadMaxima(String codigo, int cap) { // ACTUALIZACIÓN
        try {
            String res = modelo.actualizarCapacidadMaxima(codigo, cap) ? "Capacidad máxima actualizada." : "No encontrado.";
            return BackupOperaciones.logAndReturn("actualizarCapacidadMaxima", "codigo=" + codigo + ";cap=" + cap, res); // ACTUALIZACIÓN
        } catch (IllegalArgumentException e) {
            return BackupOperaciones.logAndReturn("actualizarCapacidadMaxima", "codigo=" + codigo + ";cap=" + cap,
                    "Error: " + e.getMessage()); // ACTUALIZACIÓN
        }
    }
    
}
