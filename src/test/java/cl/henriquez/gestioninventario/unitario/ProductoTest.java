package cl.henriquez.gestioninventario.unitario;

import cl.henriquez.gestioninventario.modelo.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ProductoTest {

    private Producto producto;

    @BeforeEach
    void setUp() {
        System.out.println(">> setUp Producto");
        
        // Producto base para la mayoría de pruebas
        producto = new Producto("p001", "Laptop HP", "Laptop HP 15-dw1004la", 850000.0, 10);
    }

    @Test
    void testCreacionProducto_Basico() {
        // Verificaciones de creación
        assertNotNull(producto, "El producto no debería ser nulo");
        assertEquals("P001", producto.getCodigo(), "El código del producto debería normalizarse a mayúsculas");
        assertEquals("Laptop HP", producto.getNombre(), "El nombre del producto no coincide");
        assertEquals("Laptop HP 15-dw1004la", producto.getDescripcion(), "La descripción del producto no coincide");
        assertEquals(850000.0, producto.getPrecio(), 0.001, "El precio del producto no coincide");
        assertEquals(10, producto.getCantidadStock(), "El stock del producto no coincide");

        // Verificaciones de valores por defecto
        assertEquals(0, producto.getStockMinimo(), "El stock mínimo del producto por defecto debería ser 0");
        assertEquals(Integer.MAX_VALUE, producto.getCapacidadMaxima(), "La capacidad máxima del producto por defecto debería ser ilimitada (Integer.MAX_VALUE)");
    }

    @Test
    void testActualizarAtributos_Precio_Nombre_Descripcion_Stock() {
        // Se cambia el precio usando el método de dominio y verificamos
        producto.actualizarPrecio(799000.0);
        assertEquals(799000.0, producto.getPrecio(), 0.001, "El precio del producto no se actualizó correctamente");

        // Se cambia el nombre y descripción con setters y verificamos
        producto.setNombre("Laptop HP (Renovada)");
        producto.setDescripcion("HP 15-dw1004la con SSD 512GB");
        assertEquals("Laptop HP (Renovada)", producto.getNombre(), "El nombre del producto no se actualizó correctamente");
        assertEquals("HP 15-dw1004la con SSD 512GB", producto.getDescripcion(), "La descripción del producto no se actualizó correctamente");

        // Se cambia stock con setter y verificamos
        producto.setCantidadStock(15);
        assertEquals(15, producto.getCantidadStock(), "La cantidad del producto en stock no se actualizó correctamente");
    }

    @Test
    void testUmbrales_StockMinimo_CapacidadMaxima_Validos() {
        // Se cambia umbrales a valores válidos y verificamos
        producto.setStockMinimo(3);
        producto.setCapacidadMaxima(100);
        assertEquals(3, producto.getStockMinimo(), "El stock mínimo del producto debería ser 3");
        assertEquals(100, producto.getCapacidadMaxima(), "La capacidad máxima del producto debería ser 100");
    }

    @Test
    void testValidaciones_DeberianLanzarIllegalArgumentException() {
        // Precio negativo
        IllegalArgumentException exPrecio = assertThrows(
                IllegalArgumentException.class,
                () -> producto.setPrecio(-1),
                "Precio negativo debería lanzar IllegalArgumentException"
        );
        assertEquals("El precio no puede ser negativo", exPrecio.getMessage());

        // Stock negativo
        IllegalArgumentException exStock = assertThrows(
                IllegalArgumentException.class,
                () -> producto.setCantidadStock(-5),
                "Stock negativo debería lanzar IllegalArgumentException"
        );
        assertEquals("El stock no puede ser negativo", exStock.getMessage());

        // Stock mínimo negativo
        IllegalArgumentException exMin = assertThrows(
                IllegalArgumentException.class,
                () -> producto.setStockMinimo(-1),
                "Stock mínimo negativo debería lanzar IllegalArgumentException"
        );
        assertEquals("Stock mínimo no puede ser negativo", exMin.getMessage());

        // Capacidad máxima <= 0
        IllegalArgumentException exCap = assertThrows(
                IllegalArgumentException.class,
                () -> producto.setCapacidadMaxima(0),
                "Capacidad máxima <= 0 debería lanzar IllegalArgumentException"
        );
        assertEquals("Capacidad máxima debe ser > 0", exCap.getMessage());

        // Código nulo o en blanco (lanza desde setCodigo en el constructor)
        IllegalArgumentException exCodigoNull = assertThrows(
                IllegalArgumentException.class,
                () -> new Producto(null, "X", "Y", 1.0, 1),
                "Código nulo en constructor debería lanzar IllegalArgumentException"
        );
        assertEquals("Código inválido", exCodigoNull.getMessage());

        IllegalArgumentException exCodigoBlank = assertThrows(
                IllegalArgumentException.class,
                () -> new Producto("   ", "X", "Y", 1.0, 1),
                "Código en blanco en constructor debería lanzar IllegalArgumentException"
        );
        assertEquals("Código inválido", exCodigoBlank.getMessage());
    }

    @Test
    void testObtenerDescripcionDetallada() {
        // Se obtiene la descripción detallada
        String det = producto.obtenerDescripcionDetallada();
        
        // Se verifica que la descripción contiene toda la información esperada
        assertNotNull(det, "La descripción detallada no debería ser nula");
        assertTrue(det.contains("Código: P001"), "La descripción detallada debería contener el código");
        assertTrue(det.contains("Nombre: Laptop HP"), "La descripción detallada debería contener el nombre");
        assertTrue(det.contains("Descripción: Laptop HP 15-dw1004la"), "La descripción detallada debería contener la descripción");
        assertTrue(det.contains("Precio: $850000.0"), "La descripción detallada debería contener el precio");
        assertTrue(det.contains("Stock: 10"), "La descripción detallada debería contener el stock");
        assertTrue(det.contains("Stock mínimo: 0"), "La descripción detallada debería contener el stock mínimo por defecto");
        assertTrue(det.contains("Capacidad máx.: Ilimitada"), "La descripción detallada debería indicar capacidad ilimitada por defecto");
    }
}

