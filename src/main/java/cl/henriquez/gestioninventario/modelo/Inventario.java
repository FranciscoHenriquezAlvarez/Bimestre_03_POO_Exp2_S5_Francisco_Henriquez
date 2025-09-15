package cl.henriquez.gestioninventario.modelo;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime; // ACTUALIZACIÓN
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Comparator; // ACTUALIZACIÓN
import cl.henriquez.gestioninventario.util.CsvUtils; // ACTUALIZACIÓN

public class Inventario {

    private final Map<String, Producto> productos;
    private final List<Movimiento> movimientos;  // ACTUALIZACIÓN: Bitácora de movimientos de stock en memoria (compra/venta/devolución/ajuste).

    public Inventario() {
        productos = new HashMap<>();
        movimientos = new ArrayList<>(); // ACTUALIZACIÓN
    }
    
    // ACTUALIZACIÓN: utilidades privadas
    private String normalizarCodigo(String codigo) {
        return (codigo == null) ? null : codigo.trim().toUpperCase(Locale.ROOT);
    }

    // ACTUALIZACIÓN: ya no imprime; devuelve boolean
    public boolean agregarProducto(Producto producto) {
        if (producto == null) {
            return false; // ACTUALIZACIÓN
        }
        String codigo = normalizarCodigo(producto.getCodigo());
        if (codigo == null || codigo.isBlank()) {
            return false; // ACTUALIZACIÓN
        }
        if (productos.containsKey(codigo)) {
            return false; // ACTUALIZACIÓN
        }
        producto.setCodigo(codigo);
        productos.put(codigo, producto);
        return true;
    }

    public boolean eliminarProducto(String codigo) {
        return productos.remove(normalizarCodigo(codigo)) != null; // ACTUALIZACIÓN
    }

    public Producto buscarProductoPorCodigo(String codigo) {
        return productos.get(normalizarCodigo(codigo));
    }

    public List<Producto> buscarProductosPorNombre(String nombre) {
        List<Producto> resultados = new ArrayList<>();
        if (nombre == null) {
            return resultados; // ACTUALIZACIÓN
        }
        String nombreLower = nombre.toLowerCase(Locale.ROOT); // ACTUALIZACIÓN
        for (Producto producto : productos.values()) {
            String n = producto.getNombre();
            if (n != null && n.toLowerCase(Locale.ROOT).contains(nombreLower)) {
                resultados.add(producto);
            }
        }
        return resultados;
    }

    public List<Producto> listarProductos() {
        return new ArrayList<>(productos.values());
    }

    // ACTUALIZACIÓN: nuevo método que devuelve la lista ordenada por nombre (asc, case-insensitive)
    public List<Producto> listarProductosOrdenadosPorNombre() { // ACTUALIZACIÓN
        List<Producto> lista = new ArrayList<>(productos.values()); // ACTUALIZACIÓN
        lista.sort( // ACTUALIZACIÓN
                Comparator.comparing(
                        (Producto p) -> p.getNombre() == null ? "" : p.getNombre().toLowerCase(Locale.ROOT)
                )
        );
        return lista; // ACTUALIZACIÓN
    }
    
    // ===== ACTUALIZACIÓN: operaciones de movimientos que actualizan stock automáticamente =====
    public boolean registrarCompra(String codigo, int cantidad) { // ACTUALIZACIÓN
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad debe ser > 0");
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) return false;
        int antes = p.getCantidadStock();
        int despues = antes + cantidad;
        p.setCantidadStock(despues);
        movimientos.add(new Movimiento(LocalDateTime.now(), p.getCodigo(), MovimientoTipo.COMPRA, cantidad, antes, despues));
        return true;
    }
    
    public boolean registrarVenta(String codigo, int cantidad) { // ACTUALIZACIÓN
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad debe ser > 0");
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) return false;
        int antes = p.getCantidadStock();
        if (antes < cantidad) throw new IllegalArgumentException("Stock insuficiente");
        int despues = antes - cantidad;
        p.setCantidadStock(despues);
        movimientos.add(new Movimiento(LocalDateTime.now(), p.getCodigo(), MovimientoTipo.VENTA, -cantidad, antes, despues));
        return true;
    }

    public boolean registrarDevolucion(String codigo, int cantidad) { // ACTUALIZACIÓN
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad debe ser > 0");
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) return false;
        int antes = p.getCantidadStock();
        int despues = antes + cantidad;
        p.setCantidadStock(despues);
        movimientos.add(new Movimiento(LocalDateTime.now(), p.getCodigo(), MovimientoTipo.DEVOLUCION, cantidad, antes, despues));
        return true;
    }
    
    public List<Movimiento> listarMovimientos() { // ACTUALIZACIÓN
        var copia = new ArrayList<>(movimientos); // ACTUALIZACIÓN
        copia.sort((a, b) -> b.getFechaHora().compareTo(a.getFechaHora())); // ACTUALIZACIÓN
        return copia; // ACTUALIZACIÓN
    }
    
    public boolean registrarAjusteManual(String codigo, int nuevoStock) { // ACTUALIZACIÓN opción 7
        if (nuevoStock < 0) throw new IllegalArgumentException("Stock no puede ser negativo");
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) return false;
        int antes = p.getCantidadStock();
        p.setCantidadStock(nuevoStock);
        int delta = nuevoStock - antes;
        movimientos.add(new Movimiento(LocalDateTime.now(), p.getCodigo(), MovimientoTipo.AJUSTE, delta, antes, nuevoStock));
        return true;
    }

    // ===== ACTUALIZACIÓN: Setters de umbrales: stock mínimo y capacidad máxima =====
    public boolean actualizarStockMinimo(String codigo, int nuevoMinimo) { // ACTUALIZACIÓN
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) {
            return false;
        }
        if (nuevoMinimo < 0) {
            throw new IllegalArgumentException("Stock mínimo no puede ser negativo");
        }
        p.setStockMinimo(nuevoMinimo);
        return true;
    }

    public boolean actualizarCapacidadMaxima(String codigo, int nuevaCapacidad) { // ACTUALIZACIÓN
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) {
            return false;
        }
        if (nuevaCapacidad <= 0) {
            throw new IllegalArgumentException("Capacidad máxima debe ser > 0");
        }
        p.setCapacidadMaxima(nuevaCapacidad);
        return true;
    }

    public String generarInformeComoTexto() { // ACTUALIZACIÓN: no imprime, solo devuelve String
        StringBuilder sb = new StringBuilder();
        sb.append("=== INFORME DE INVENTARIO ===\n");
        sb.append("Total de productos: ").append(productos.size()).append('\n');
        sb.append("--------------------------------\n");
        for (Producto p : listarProductosOrdenadosPorNombre()) { // ACTUALIZACIÓN
            sb.append(p.obtenerDescripcionDetallada()).append('\n');
            sb.append("--------------------------------\n");
        }

        // ===== ACTUALIZACIÓN: sección de alertas =====
        StringBuilder alertas = new StringBuilder(); // ACTUALIZACIÓN
        for (Producto p : listarProductosOrdenadosPorNombre()) { // ACTUALIZACIÓN
            int stock = p.getCantidadStock();
            if (stock < p.getStockMinimo()) {
                alertas.append("⚠ Bajo mínimo -> ")
                        .append(p.getCodigo()).append(" (")
                        .append(p.getNombre()).append("): stock=")
                        .append(stock).append(" < min=")
                        .append(p.getStockMinimo()).append('\n');
            }
            if (stock > p.getCapacidadMaxima()) {
                alertas.append("⚠ Sobre capacidad -> ")
                        .append(p.getCodigo()).append(" (")
                        .append(p.getNombre()).append("): stock=")
                        .append(stock).append(" > cap=")
                        .append(p.getCapacidadMaxima()).append('\n');
            }
        }
        if (alertas.length() > 0) {
            sb.append("\n=== ALERTAS DE STOCK ===\n"); // ACTUALIZACIÓN
            sb.append(alertas); // ACTUALIZACIÓN
        } else {
            sb.append("\n=== ALERTAS DE STOCK ===\nSin alertas.\n"); // ACTUALIZACIÓN
        }

        return sb.toString();
    }

    public boolean actualizarPrecio(String codigo, double nuevoPrecio) {
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) {
            return false;
        }
        if (nuevoPrecio < 0) {
            throw new IllegalArgumentException("Precio negativo");
        }
        p.setPrecio(nuevoPrecio);
        return true;
    }

    // ACTUALIZACIÓN: mantener compatibilidad pero forzar registro en bitácora
    @Deprecated // ACTUALIZACIÓN: preferir registrarAjusteManual
    public boolean actualizarStock(String codigo, int nuevoStock) {
        return registrarAjusteManual(codigo, nuevoStock); // ACTUALIZACIÓN
    }

    public boolean actualizarNombre(String codigo, String nuevoNombre) {
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) {
            return false;
        }
        p.setNombre(nuevoNombre);
        return true;
    }

    public boolean actualizarDescripcion(String codigo, String nuevaDescripcion) {
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) {
            return false;
        }
        p.setDescripcion(nuevaDescripcion);
        return true;
    }

    public void exportarCSV(Path path) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            w.write("codigo;nombre;descripcion;precio;cantidad");
            w.newLine();
            for (Producto p : productos.values()) {
                w.write(String.join(";",
                        CsvUtils.limpiarTextoParaCSV(p.getCodigo()),
                        CsvUtils.limpiarTextoParaCSV(p.getNombre()),
                        CsvUtils.limpiarTextoParaCSV(p.getDescripcion()),
                        Double.toString(p.getPrecio()),
                        Integer.toString(p.getCantidadStock())
                ));
                w.newLine();
            }
        }
    }

    public static final class ResultadoImportacion {

        public final int leidas, nuevas, actualizadas, fallidas;

        public ResultadoImportacion(int leidas, int nuevas, int actualizadas, int fallidas) {
            this.leidas = leidas;
            this.nuevas = nuevas;
            this.actualizadas = actualizadas;
            this.fallidas = fallidas;
        }
    }

    public ResultadoImportacion importarCSV(Path path) throws IOException {
        int leidas = 0, nuevas = 0, actualizadas = 0, fallidas = 0;

        try (BufferedReader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line = r.readLine(); // header
            while ((line = r.readLine()) != null) {
                leidas++;

                String[] cols = line.split(";", -1);
                if (cols.length < 5) {
                    fallidas++;
                    continue;
                }

                String codigo = normalizarCodigo(cols[0]);
                String nombre = cols[1].trim();
                String desc = cols[2].trim();
                String precioStr = cols[3].trim();
                String stockStr = cols[4].trim();

                if (codigo == null || codigo.isEmpty()) {
                    fallidas++;
                    continue;
                }

                try {
                    double precio = Double.parseDouble(precioStr);
                    int cantidad = Integer.parseInt(stockStr);

                    if (productos.containsKey(codigo)) {
                        Producto p = productos.get(codigo);
                        p.setPrecio(precio);
                        p.setCantidadStock(cantidad);
                        p.setNombre(nombre);
                        p.setDescripcion(desc);
                        actualizadas++;
                    } else {
                        // ACTUALIZACIÓN: // Si el código no está registrado, crear y añadir el Producto al inventario
                        Producto p = new Producto(codigo, nombre, desc, precio, cantidad); // ACTUALIZACIÓN
                        productos.put(codigo, p);
                        nuevas++;
                    }
                } catch (NumberFormatException e) { // ACTUALIZACIÓN
                    fallidas++;
                } catch (IllegalArgumentException e) { // ACTUALIZACIÓN
                    fallidas++;
                }
            }
        }
        return new ResultadoImportacion(leidas, nuevas, actualizadas, fallidas);
    }

}
