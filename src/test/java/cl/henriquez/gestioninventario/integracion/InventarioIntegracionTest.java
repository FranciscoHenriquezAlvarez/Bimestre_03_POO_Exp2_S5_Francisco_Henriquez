package cl.henriquez.gestioninventario.integracion;

import cl.henriquez.gestioninventario.modelo.Inventario;
import cl.henriquez.gestioninventario.modelo.Movimiento;
import cl.henriquez.gestioninventario.modelo.MovimientoTipo;
import cl.henriquez.gestioninventario.modelo.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class InventarioIntegracionTest {

    private Inventario inventario;
    private Producto producto1;
    private Producto producto2;
    private Producto producto3;

    @BeforeEach
    void setUp() {
        System.out.println(">> setUp InventarioIntegracion");
        inventario = new Inventario();

        // Producto base para la mayoría de pruebas
        producto1 = new Producto("P001", "Laptop HP", "Laptop HP 15-dw1004la", 850000.0, 10);
        producto2 = new Producto("P002", "Teclado Mecánico", "Teclado Mecánico RGB", 75000.0, 25);
        producto3 = new Producto("P003", "Mouse Inalámbrico", "Mouse Logitech MX Master 3", 99000.0, 15);

        // Se agregan productos al inventario
        assertTrue(inventario.agregarProducto(producto1), "El producto P001 debería agregarse");
        assertTrue(inventario.agregarProducto(producto2), "El producto P002 debería agregarse");
    }

    @Test
    void testAgregarProductoYBuscarPorCodigo() {
        // Se verifica que los productos se agregaron correctamente
        Producto encontrado1 = inventario.buscarProductoPorCodigo("P001");
        assertNotNull(encontrado1, "El producto P001 debería existir en el inventario");
        assertEquals("Laptop HP", encontrado1.getNombre(), "El nombre del producto no coincide, debería ser - Laptop HP");

        Producto encontrado2 = inventario.buscarProductoPorCodigo("P002");
        assertNotNull(encontrado2, "El producto P002 debería existir en el inventario");
        assertEquals("Teclado Mecánico", encontrado2.getNombre(), "El nombre del producto no coincide, debería ser - Teclado Mecánico");

        // Se verifica que un producto no agregado no existe
        Producto noExistente = inventario.buscarProductoPorCodigo("P999");
        assertNull(noExistente, "P999 no debería existir en el inventario");
    }

    @Test
    void testBuscarProductosPorNombre() {
        // Se agrega un producto con nombre similar para probar búsqueda
        Producto productoSimilar = new Producto("P004", "Laptop Dell", "Laptop Dell Inspiron 15", 900000.0, 8);
        assertTrue(inventario.agregarProducto(productoSimilar), "P004 debería agregarse");

        // Se busca el producto que contengan "Laptop"
        List<Producto> resultados = inventario.buscarProductosPorNombre("Laptop");
        assertEquals(2, resultados.size(), "Deberían encontrarse 2 productos con 'Laptop' en el nombre");

        Set<String> codigos = resultados.stream().map(Producto::getCodigo).collect(Collectors.toSet());
        assertTrue(codigos.contains("P001"), "La búsqueda por 'Laptop' debería incluir el producto P001 - Laptop HP");
        assertTrue(codigos.contains("P004"), "La búsqueda por 'Laptop' debería incluir el producto P004 - Laptop Dell");

        List<Producto> resultadosVacios = inventario.buscarProductosPorNombre("Tablet");
        assertTrue(resultadosVacios.isEmpty(), "No deberían encontrarse productos con 'Tablet' en el nombre");
    }

    @Test
    void testEliminarProducto() {
        // Se verifica que el producto existe antes de eliminarlo
        assertNotNull(inventario.buscarProductoPorCodigo("P001"), "El producto P001 debería existir antes de eliminarlo");

        // Se elimina el producto
        assertTrue(inventario.eliminarProducto("P001"), "Eliminar el producto P001 debería retornar true");

        // Se verifica que el producto ya no existe
        assertNull(inventario.buscarProductoPorCodigo("P001"), "El producto P001 no debería existir tras eliminarlo");

        // Se verifica que el otro producto sigue existiendo
        assertNotNull(inventario.buscarProductoPorCodigo("P002"), "El producto P002 debería seguir existiendo tras eliminar P001");

        // Se intenta eliminar un producto que no existe
        assertFalse(inventario.eliminarProducto("P999"), "Eliminar P999 debería retornar false (no existe)"); // No debería lanzar excepción
    }

    @Test
    void testListarProductos() {
        // Lista de todos los productos
        List<Producto> todos = inventario.listarProductos();

        // Se verifica que la lista contiene los productos agregados
        assertEquals(2, todos.size(), "Debería haber 2 productos en el inventario");

        // Se verifica que los productos en la lista son los correctos
        Set<String> codigos = todos.stream().map(Producto::getCodigo).collect(Collectors.toSet());
        assertTrue(codigos.contains("P001"), "El producto P001 debería estar en la lista");
        assertTrue(codigos.contains("P002"), "El producto P002 debería estar en la lista");
    }

    @Test
    void testIntegracionCompleta_UsandoMetodosDeInventario() {
        // Se realiza una prueba de flujo completo (agregar, buscar, actualizar y eliminar)
        Producto nuevo = new Producto("P005", "Monitor 24\"", "Monitor LED 24 pulgadas", 200000.0, 12);

        // 1. Agregar nuevo producto
        assertTrue(inventario.agregarProducto(nuevo), "El producto P005 debería agregarse");

        // 2. Buscar el producto agregado
        Producto encontrado = inventario.buscarProductoPorCodigo("P005");
        assertNotNull(encontrado, "El producto P005 debería poder buscarse tras agregarse");
        assertEquals("Monitor 24\"", encontrado.getNombre(), "Nombre del producto P005 no coincide");

        // 3.1 Actualizar el precio del producto
        Producto actualizado = inventario.buscarProductoPorCodigo("P005");
        assertTrue(inventario.actualizarPrecio("P005", 180000.0), "Actualizar precio del producto P005 debería retornar true");
        assertEquals(180000.0, actualizado.getPrecio(), 0.001, "Precio del producto P005 debería ser 180000.0");

        // 3.2 Actualizar el nombre del producto
        assertTrue(inventario.actualizarNombre("P005", "Monitor 24\" FHD"), "Actualizar nombre del producto P005 debería retornar true");
        assertEquals("Monitor 24\" FHD", actualizado.getNombre(), "Nombre del producto P005 debería ser 'Monitor 24\" FHD'");

        // 3.3 Actualizar la descripcion del producto
        assertTrue(inventario.actualizarDescripcion("P005", "Monitor LED 24\" Full HD"), "Actualizar descripción del producto P005 debería retornar true");
        assertEquals("Monitor LED 24\" Full HD", actualizado.getDescripcion(), "Descripción del producto P005 debería ser 'Monitor LED 24\" Full HD'");

        // 4. Eliminar el producto
        assertTrue(inventario.eliminarProducto("P005"), "Eliminar el producto P005 debería retornar true");

        // 5. Verificar que ya no existe
        assertNull(inventario.buscarProductoPorCodigo("P005"), "El producto P005 no debería existir tras eliminarlo");

        // 6. Verificamos que los productos originales siguen existiendo
        assertNotNull(inventario.buscarProductoPorCodigo("P001"), "El producto P001 debería seguir existiendo");
        assertNotNull(inventario.buscarProductoPorCodigo("P002"), "El producto P002 debería seguir existiendo");
    }

    @Test
    void testCoherenciaEstadoInventario() {
        // Se verifica el estado inicial
        assertEquals(2, inventario.listarProductos().size(), "Inicialmente debería haber 2 productos");

        // Se agrega un producto y verificar el nuevo estado
        assertTrue(inventario.agregarProducto(producto3), "El producto P003 debería agregarse correctamente");
        assertEquals(3, inventario.listarProductos().size(), "Debería haber 3 productos tras agregar P003");

        // Se elimina un producto y verificar el nuevo estado
        assertTrue(inventario.eliminarProducto("P001"), "Eliminar P001 debería retornar true");
        assertEquals(2, inventario.listarProductos().size(), "Debería haber 2 productos tras eliminar P001");

        // Se verifica que el producto eliminado ya no existe
        assertNull(inventario.buscarProductoPorCodigo("P001"), "El producto P001 no debería existir tras eliminarlo");

        // Se verifica que los productos restantes son los correctos
        Set<String> restantes = inventario.listarProductos().stream()
                .map(Producto::getCodigo)
                .collect(Collectors.toSet());
        assertTrue(restantes.contains("P002"), "El producto P002 debería seguir existiendo");
        assertTrue(restantes.contains("P003"), "El producto P003 debería seguir existiendo");
    }

    @Test
    void testNoPermiteDuplicados() {
        // Se intenta crear un producto con un código YA existente (P001)
        Producto duplicado = new Producto("P001", "Otro", "Otro", 1.0, 1);

        // Se agrega un duplicado debe devolver false
        assertFalse(inventario.agregarProducto(duplicado), "No debería poder agregarse un producto con código duplicado");

        // El tamaño del inventario se mantiene (no se agrega nada)
        assertEquals(2, inventario.listarProductos().size(), "El tamaño del inventario no debería cambiar tras el intento de codigo duplicado");
    }

    @Test
    void testNormalizaCodigoEnBusquedasYEliminacion() {
        // Se busca por código debe ser case-insensitive (normalización a upper)        
        assertNotNull(inventario.buscarProductoPorCodigo("p001"), "Buscar producto 'p001' (minúsculas) debería encontrar el producto P001 gracias a la normalización");

        // Se elimina el producto 'p001' en minúsculas debe funcionar por la misma normalización
        assertTrue(inventario.eliminarProducto("p001"), "Eliminar producto 'p001' (minúsculas) debería funcionar por normalización");

        // Luego de eliminar, ya no debe existir el producto (da igual el caso)
        assertNull(inventario.buscarProductoPorCodigo("P001"), "Tras eliminar el producto 'p001', P001 no debería existir");
    }

    @Test
    void testActualizacionVariosCamposDesdeInventario() {
        // Se actualiza los 3 campos a través de los métodos del Inventario
        assertTrue(inventario.actualizarPrecio("P002", 70000.0), "Actualizar precio del producto P002 debería retornar true");
        assertTrue(inventario.actualizarNombre("P002", "Teclado Mecánico TKL"), "Actualizar el nombre del producto P002 debería retornar true");
        assertTrue(inventario.actualizarDescripcion("P002", "Teclado RGB TKL"), "Actualizar la descripción del producto P002 debería retornar true");

        // Se verifica que los cambios se reflejan en el objeto guardado
        Producto p2 = inventario.buscarProductoPorCodigo("P002");
        assertEquals(70000.0, p2.getPrecio(), 0.001, "El precio del producto P002 debería ser 70000.0");
        assertEquals("Teclado Mecánico TKL", p2.getNombre(), "El Nombre del producto P002 debería ser 'Teclado Mecánico TKL'");
        assertEquals("Teclado RGB TKL", p2.getDescripcion(), "La Descripción del producto P002 debería ser 'Teclado RGB TKL'");

        // Se actualiza un código inexistente debe devolver false
        assertFalse(inventario.actualizarPrecio("NOPE", 1.0), "Actualizar precio de un código inexistente (NOPE) debería retornar false");
        assertFalse(inventario.actualizarNombre("NOPE", "X"), "Actualizar nombre de un código inexistente (NOPE) debería retornar false");
        assertFalse(inventario.actualizarDescripcion("NOPE", "Y"), "Actualizar descripción de un código inexistente (NOPE) debería retornar false");
    }

    @Test
    void testMovimientosBasicos_Compra_Venta_Devolucion_Ajuste() {
        // Se parte del stock inicial de P001 = 10
        Producto p = inventario.buscarProductoPorCodigo("P001");
        assertNotNull(p, "El producto P001 debería existir para probar movimientos");
        assertEquals(10, p.getCantidadStock(), "Stock inicial del producto P001 debería ser 10");

        // Se registra una serie de movimientos
        assertTrue(inventario.registrarCompra("P001", 5), "Compra de 5 unidades del producto P001 debería retornar true");
        assertTrue(inventario.registrarVenta("P001", 3), "Venta de 3 unidades del producto P001 debería retornar true");
        assertTrue(inventario.registrarDevolucion("P001", 2), "Devolución de 2 unidades del producto P001 debería retornar true");
        
        // Stock debe ser 14
        assertEquals(14, inventario.buscarProductoPorCodigo("P001").getCantidadStock(), "Stock del producto P001 debería ser 14");

        // Stock final debe ser 20
        assertTrue(inventario.registrarAjusteManual("P001", 20), "Ajuste manual a 20 unidades del producto P001 debería retornar true");        
        assertEquals(20, inventario.buscarProductoPorCodigo("P001").getCantidadStock(), "Stock final del producto P001 debería ser 20");

        // Se registran 4 movimientos para el producto P001
        List<Movimiento> movs = inventario.listarMovimientos().stream()
                .filter(m -> "P001".equals(m.getCodigoProducto()))
                .collect(Collectors.toList());
        assertEquals(4, movs.size(), "Debería haber 4 movimientos registrados para el producto P001");

        Set<MovimientoTipo> tipos = movs.stream().map(Movimiento::getTipo).collect(Collectors.toSet());
        assertTrue(tipos.contains(MovimientoTipo.COMPRA), "Debería existir un movimiento de COMPRA");
        assertTrue(tipos.contains(MovimientoTipo.VENTA), "Debería existir un movimiento de VENTA");
        assertTrue(tipos.contains(MovimientoTipo.DEVOLUCION), "Debería existir un movimiento de DEVOLUCIÓN");
        assertTrue(tipos.contains(MovimientoTipo.AJUSTE), "Debería existir un movimiento de AJUSTE");

        // Ajuste: antes=14, después=20, delta=+6
        Movimiento ajuste = movs.stream()
                .filter(m -> m.getTipo() == MovimientoTipo.AJUSTE)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Debería existir un movimiento de AJUSTE"));
        assertEquals(14, ajuste.getStockAntes(), "Antes del ajuste, stock debería ser 14");
        assertEquals(20, ajuste.getStockDespues(), "Después del ajuste, stock debería ser 20");
        assertEquals(6, ajuste.getCantidad(), "Delta del ajuste debería ser 6 (20-14)");
    }

    @Test
    void testGenerarInformeComoTexto() {
        // Se genera el informe textual
        String informe = inventario.generarInformeComoTexto();
        
        // El informe debe existir y contener información clave del inventario
        assertNotNull(informe, "El informe no debería ser null");
        assertTrue(informe.contains("INFORME DE INVENTARIO"), "El informe debería incluir el título");
        assertTrue(informe.contains("Total de productos: 2"), "El informe debería reflejar 2 productos");
        assertTrue(informe.contains("Laptop HP"), "El informe debería incluir 'Laptop HP'");
        assertTrue(informe.contains("Teclado Mecánico"), "El informe debería incluir 'Teclado Mecánico'");
    }

    @Test
    void testExportarEImportarCSV(@TempDir Path tempDir) throws Exception {
        // Exportación
        Path exportPath = tempDir.resolve("inventario_export.csv");
        inventario.exportarCSV(exportPath);
        assertTrue(Files.exists(exportPath), "El archivo CSV exportado debería existir");
        assertTrue(Files.size(exportPath) > 0, "El CSV exportado no debería estar vacío");

        // Importación 
        Inventario inv2 = new Inventario();
        Path importPath = tempDir.resolve("inventario_import.csv");
        String csv
                = "codigo;nombre;descripcion;precio;cantidad\n"
                + "P777;Parlantes;Parlantes 2.0;39990.0;4\n"
                + "P778;Cable HDMI;Cable 2m;5990.0;20\n";
        Files.writeString(importPath, csv, StandardCharsets.UTF_8);

        // Importación (actualización)
        Inventario.ResultadoImportacion r1 = inv2.importarCSV(importPath);
        assertEquals(2, r1.leidas, "Primera importación: deberían leerse 2 filas de datos");
        assertEquals(2, r1.nuevas, "Primera importación: deberían crearse 2 productos nuevos");
        assertEquals(0, r1.actualizadas,"Primera importación: no debería haber productos actualizados");
        assertEquals(0, r1.fallidas, "Primera importación: no debería haber filas fallidas");

        assertNotNull(inv2.buscarProductoPorCodigo("P777"), "El producto P777 debería existir tras importar");
        assertNotNull(inv2.buscarProductoPorCodigo("P778"), "El producto P778 debería existir tras importar");
        assertEquals(2, inv2.listarProductos().size(), "El inventario importado debería tener 2 productos");

        String csvUpdate
                = "codigo;nombre;descripcion;precio;cantidad\n"
                + "P777;Parlantes;Parlantes 2.0;44990.0;5\n"
                + "P778;Cable HDMI;Cable 2m alta velocidad;6990.0;18\n";
        Files.writeString(importPath, csvUpdate, StandardCharsets.UTF_8);

        Inventario.ResultadoImportacion r2 = inv2.importarCSV(importPath);
        assertEquals(2, r2.leidas, "Segunda importación: deberían leerse 2 filas");
        assertEquals(0, r2.nuevas, "Segunda importación: no deberían crearse nuevos productos");
        assertEquals(2, r2.actualizadas, "Segunda importación: deberían actualizarse 2 productos existentes");
        assertEquals(0, r2.fallidas, "Segunda importación: no debería haber filas fallidas");

        assertEquals(44990.0, inv2.buscarProductoPorCodigo("P777").getPrecio(), 0.001, "Tras la actualización, el producto P777 debería quedar con precio 44990.0");
        assertEquals(18, inv2.buscarProductoPorCodigo("P778").getCantidadStock(), "Tras la actualización, el producto P778 debería quedar con stock 18");
    }
}
