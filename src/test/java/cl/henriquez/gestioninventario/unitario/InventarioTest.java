package cl.henriquez.gestioninventario.unitario;

import cl.henriquez.gestioninventario.modelo.Inventario;
import cl.henriquez.gestioninventario.modelo.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class InventarioTest {

    private Inventario inventario;
    private Producto producto1;
    private Producto producto2;
    private Producto producto3;

    @BeforeEach
    void setUp() {
        System.out.println(">> setUp Inventario");
        inventario = new Inventario();

        // Producto base para la mayoría de pruebas
        producto1 = new Producto("P001", "Laptop HP", "Laptop HP 15-dw1004la", 850000.0, 10);
        producto2 = new Producto("P002", "Teclado Mecánico", "Teclado Mecánico RGB", 75000.0, 25);
        producto3 = new Producto("P003", "Mouse Inalámbrico", "Mouse Logitech MX Master 3", 99000.0, 15);
    }

    @Test
    void testAgregarProducto_Ok() {
        // Se agrega el producto al inventario
        assertTrue(inventario.agregarProducto(producto1), "Agregar el producto P001 debería retornar true");

        // Se verifica que el producto se agregó de forma correcta
        Producto encontrado = inventario.buscarProductoPorCodigo("P001");
        assertNotNull(encontrado, "El producto P001 debería existir en el inventario");
        assertEquals("Laptop HP", encontrado.getNombre(), "El nombre del producto P001 no coincide");

        // Se verifica que el inventario contiene el producto
        List<Producto> todos = inventario.listarProductos();
        assertEquals(1, todos.size(), "El inventario debería tener 1 producto después de agregar");
        assertTrue(todos.contains(producto1), "La lista debería contener el producto agregado");
    }

    @Test
    void testAgregarProducto_Nulo() {
        // Se intenta agregar un producto que se encuentra nulo
        assertFalse(inventario.agregarProducto(null), "Agregar el producto nulo debería retornar false");
        
        // Se verifica que el inventario se mantiene aun vacío
        assertTrue(inventario.listarProductos().isEmpty(), "El inventario debería permanecer vacío tras intentar agregar nulo");
    }

    @Test
    void testAgregarProducto_Duplicado_MismoCodigo() {
        // Se agrega un producto
        assertTrue(inventario.agregarProducto(producto1), "Agregar producto P001 debería retornar true");

        // Aqui creamos otro producto con el mismo código
        Producto duplicado = new Producto("p001", "Otro", "Otro", 1.0, 1); // minúsculas para verificar normalización también
        
        // Se agrega el producto duplicado
        assertFalse(inventario.agregarProducto(duplicado), "No debería poder agregarse un producto con código duplicado");

        // Se verifica que solo hay un producto en el inventario
        assertEquals(1, inventario.listarProductos().size(), "El inventario debería seguir con 1 producto (no se agrega duplicado)");
        
        // Se verifica que el producto original no fue reemplazado
        assertEquals("Laptop HP", inventario.buscarProductoPorCodigo("P001").getNombre(), "No debe reemplazarse el producto original");
    }

    // ===== Eliminar producto =====
    @Test
    void testEliminarProducto_Ok() {
        // Se agrega el productos al inventario
        assertTrue(inventario.agregarProducto(producto1), "Agregar el producto P001 debería retornar true");
        assertTrue(inventario.agregarProducto(producto2), "Agregar el producto P002 debería retornar true");

        // Se elimina un producto
        assertTrue(inventario.eliminarProducto("P001"), "Eliminar P001 debería retornar true");
        
        // Se verifica que el producto fue eliminado
        assertNull(inventario.buscarProductoPorCodigo("P001"), "P001 no debería existir tras eliminar");
        
        // Se verifica que el otro producto sigue existiendo
        assertNotNull(inventario.buscarProductoPorCodigo("P002"), "P002 debería seguir existiendo");
        
        // Se verifica que el inventario ahora tiene 1 producto
        assertEquals(1, inventario.listarProductos().size(), "Debería quedar 1 producto tras eliminar P001");
    }

    @Test
    void testEliminarProducto_Inexistente() {
        // Se agrega un producto al inventario
        assertTrue(inventario.agregarProducto(producto1), "Agregar el producto P001 debería retornar true");
        
        // Se verifica que hay 1 producto en el inventario
        assertEquals(1, inventario.listarProductos().size(), "Debe haber 1 producto antes del intento de eliminar");

        // Se intenta de eliminar un producto que no existe
        assertFalse(inventario.eliminarProducto("P999"), "Eliminar un código inexistente debería retornar false");
        
        // Se verifica que el inventario sigue teniendo 1 producto
        assertEquals(1, inventario.listarProductos().size(), "El inventario no debería cambiar tras eliminar un inexistente");
    }

    @Test
    void testBuscarPorCodigo_NormalizaCase() {
        // Se agrega un productos al inventario
        assertTrue(inventario.agregarProducto(producto1), "Agregar el producto P001 debería retornar true");
        
        // Se busca un producto existente
        assertNotNull(inventario.buscarProductoPorCodigo("p001"), "La búsqueda debe ser case-insensitive por normalización");
        
        // Se elimina un producto existente
        assertTrue(inventario.eliminarProducto("p001"), "La eliminación debe funcionar con código en minúsculas por normalización");
        
        // Se verifica que el inventario
        assertNull(inventario.buscarProductoPorCodigo("P001"), "Tras eliminar, el producto P001 no debería existir (independiente del case)");
    }

    @Test
    void testBuscarProductosPorNombre_Completo_Parcial_CaseInsensitive() {
        // Se agrega unos productos al inventario
        assertTrue(inventario.agregarProducto(producto1), "Agregar el producto P001 debería retornar true");
        assertTrue(inventario.agregarProducto(producto2), "Agregar el producto P002 debería retornar true");
        assertTrue(inventario.agregarProducto(producto3), "Agregar el producto P003 debería retornar true");

        // Búsqueda exacta
        var exactos = inventario.buscarProductosPorNombre("Teclado Mecánico");
        assertEquals(1, exactos.size(), "Debería encontrarse 1 producto por coincidencia exacta");
        assertEquals("P002", exactos.get(0).getCodigo(), "El código devuelto en búsqueda exacta no coincide");

        // Búsqueda parcial
        var parciales = inventario.buscarProductosPorNombre("Laptop");
        assertEquals(1, parciales.size(), "Debería encontrarse 1 producto que contenga 'Laptop'");
        assertEquals("P001", parciales.get(0).getCodigo(), "El código devuelto en búsqueda parcial no coincide");

        // Búsqueda case-insensitive
        var caseInsensitive = inventario.buscarProductosPorNombre("lApToP");
        assertEquals(1, caseInsensitive.size(), "La búsqueda por nombre debería ser case-insensitive");
        assertEquals("P001", caseInsensitive.get(0).getCodigo(), "El código devuelto (case-insensitive) no coincide");

        // Búsqueda de un productos que no existen
        var vacios = inventario.buscarProductosPorNombre("Tablet");
        assertTrue(vacios.isEmpty(), "No deberían encontrarse productos con 'Tablet' en el nombre");

        // Búsqueda con cadena vacía
        var cadenaVacia = inventario.buscarProductosPorNombre("");
        assertEquals(3, cadenaVacia.size(), "Deberían encontrarse todos los productos con cadena vacía");

        // Búsqueda con null 
        var conNull = inventario.buscarProductosPorNombre(null);
        assertTrue(conNull.isEmpty(), "Debería devolver una lista vacía al buscar con null");
    }

    @Test
    void testListarProductos_Vacio_y_NoVacio() {
        // Se verifica que el inventario está vacío inicialmente
        assertTrue(inventario.listarProductos().isEmpty(), "Inicialmente el inventario debería estar vacío");

        // Se agrega productos al inventario
        assertTrue(inventario.agregarProducto(producto1), "Agregar el producto P001 debería retornar true");
        assertTrue(inventario.agregarProducto(producto2), "Agregar el producto P002 debería retornar true");

        // Se verifica que el inventario tiene 2 productos
        List<Producto> todos = inventario.listarProductos();
        assertEquals(2, todos.size(), "Deberían listarse 2 productos");

        // Se verifica que los productos en la lista son los correctos
        Set<String> codigos = todos.stream().map(Producto::getCodigo).collect(Collectors.toSet());
        assertTrue(codigos.contains("P001"), "La lista debería contener producto P001");
        assertTrue(codigos.contains("P002"), "La lista debería contener producto P002");
    }

    @Test
    void testListarProductosOrdenadosPorNombre() {
        // Se agregan 3 productos con nombres desordenados (y variando mayúsculas/minúsculas) al inventario
        var a = new Producto("A01", "zz-Final", "X", 1.0, 1);
        var b = new Producto("A02", "AA-Inicio", "X", 1.0, 1);
        var c = new Producto("A03", "mm-Medio", "X", 1.0, 1);

        assertTrue(inventario.agregarProducto(a));
        assertTrue(inventario.agregarProducto(b));
        assertTrue(inventario.agregarProducto(c));

        // Se listan usando el método que ordena por nombre (ascendente, case-insensitive)
        var ordenados = inventario.listarProductosOrdenadosPorNombre();
        
         // Se verifica el orden esperado: AA-Inicio, mm-Medio, zz-Final
        assertEquals("AA-Inicio", ordenados.get(0).getNombre(), "El primer elemento debería ser 'AA-Inicio'");
        assertEquals("mm-Medio", ordenados.get(1).getNombre(), "El segundo elemento debería ser 'mm-Medio'");
        assertEquals("zz-Final", ordenados.get(2).getNombre(), "El tercero elemento debería ser 'zz-Final'");
    }

    @Test
    void testGenerarInformeComoTexto_NoNulo_y_ContieneClaves() {
        // Se agregan 2 productos al inventario
        assertTrue(inventario.agregarProducto(producto1), "Agregar el producto P001 debería retornar true");
        assertTrue(inventario.agregarProducto(producto2), "Agregar el producto P002 debería retornar true");

        // Generamos el informe completo
        String informe = inventario.generarInformeComoTexto();
        
        // Verificaciones de contenido
        assertNotNull(informe, "El informe no debería ser nulo");
        assertTrue(informe.contains("INFORME DE INVENTARIO"), "El informe debería incluir el título");
        assertTrue(informe.contains("Total de productos: 2"), "El informe debería reflejar el total correcto");
        assertTrue(informe.contains("Laptop HP"), "El informe debería incluir 'Laptop HP'");
        assertTrue(informe.contains("Teclado Mecánico"), "El informe debería incluir 'Teclado Mecánico'");
    }

    @Test
    void testActualizacionesDesdeInventario() {
        // Se agrega un producto al inventario
        assertTrue(inventario.agregarProducto(producto1), "Agregar el producto P001 debería retornar true");

        // 1) Actualizar PRECIO mediante Inventario (no por setter directo de Producto)
        assertTrue(inventario.actualizarPrecio("P001", 800000.0), "Actualizar precio debería retornar true");
        assertEquals(800000.0, inventario.buscarProductoPorCodigo("P001").getPrecio(), 0.001, "Precio del producto P001 debería actualizarse");

        // 2) Actualizar NOMBRE mediante Inventario
        assertTrue(inventario.actualizarNombre("P001", "Laptop HP 2024"), "Actualizar nombre debería retornar true");
        assertEquals("Laptop HP 2024", inventario.buscarProductoPorCodigo("P001").getNombre(), "Nombre del producto P001 debería actualizarse");

        // 3) Actualizar DESCRIPCIÓN mediante Inventario
        assertTrue(inventario.actualizarDescripcion("P001", "Modelo 2024 con SSD 1TB"), "Actualizar descripción debería retornar true");
        assertEquals("Modelo 2024 con SSD 1TB", inventario.buscarProductoPorCodigo("P001").getDescripcion(), "Descripción del producto P001 debería actualizarse");

        // 4) Intentos sobre códigos inexistentes -> deben retornar false
        assertFalse(inventario.actualizarPrecio("NOPE", 1.0), "Actualizar precio de código inexistente debería retornar false");
        assertFalse(inventario.actualizarNombre("NOPE", "X"), "Actualizar nombre de código inexistente debería retornar false");
        assertFalse(inventario.actualizarDescripcion("NOPE", "Y"), "Actualizar descripción de código inexistente debería retornar false");
    }
}

