package cl.henriquez.gestioninventario.app;

import cl.henriquez.gestioninventario.controlador.ControladorInventario;
import cl.henriquez.gestioninventario.modelo.Inventario;
import cl.henriquez.gestioninventario.modelo.Producto;
import cl.henriquez.gestioninventario.vista.ConsolaVista;
import java.util.List;
import java.util.Scanner;

public class MenuPrincipal {

    // ACTUALIZACIÓN: se sustituye el acceso directo al modelo por un CONTROLADOR
    private final ControladorInventario controlador; // ACTUALIZACIÓN
    private final Scanner scanner;

    public MenuPrincipal() {
        // ACTUALIZACIÓN: se instancia inventario y lo pasamos al controlador
        Inventario inventario = new Inventario(); // ACTUALIZACIÓN
        this.controlador = new ControladorInventario(inventario); // ACTUALIZACIÓN
        this.scanner = new Scanner(System.in);
    }

    public void mostrarMenu() {
        int opcion;
        do {
            ConsolaVista.titulo("SISTEMA DE GESTIÓN DE INVENTARIO"); // ACTUALIZACIÓN
            System.out.println("1. Agregar producto");
            System.out.println("2. Eliminar producto");
            System.out.println("3. Buscar producto por código");
            System.out.println("4. Buscar productos por nombre");
            System.out.println("5. Listar todos los productos");
            System.out.println("6. Generar informe de inventario");
            System.out.println("7. Actualizar producto (precio / ajuste stock / nombre / descripcion)"); //ACTUALIZACIÓN TEXTO
            System.out.println("8. Exportar a CSV");
            System.out.println("9. Importar desde CSV");
            System.out.println("10. Registrar COMPRA"); // ACTUALIZACIÓN
            System.out.println("11. Registrar VENTA"); // ACTUALIZACIÓN
            System.out.println("12. Registrar DEVOLUCIÓN"); // ACTUALIZACIÓN
            System.out.println("13. Ver MOVIMIENTOS"); // ACTUALIZACIÓN
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");

            if (scanner.hasNextInt()) {
                opcion = scanner.nextInt();
                scanner.nextLine(); // limpiar buffer
            } else {
                scanner.nextLine(); // descartar entrada no numérica
                opcion = -1;
            }

            switch (opcion) {
                case 1 ->
                    agregarProducto(); // ACTUALIZACIÓN: todas delegan al controlador
                case 2 ->
                    eliminarProducto();
                case 3 ->
                    buscarPorCodigo();
                case 4 ->
                    buscarPorNombre();
                case 5 ->
                    listarProductos();
                case 6 ->
                    generarInforme();
                case 7 ->
                    actualizarProducto();
                case 8 ->
                    exportarCSV(); // ACTUALIZACIÓN
                case 9 ->
                    importarCSV(); // ACTUALIZACIÓN
                case 10 ->
                    registrarCompra(); // ACTUALIZACIÓN
                case 11 ->
                    registrarVenta(); // ACTUALIZACIÓN
                case 12 ->
                    registrarDevolucion(); // ACTUALIZACIÓN
                case 13 ->
                    verMovimientos(); // ACTUALIZACIÓN
                case 0 ->
                    ConsolaVista.print("Saliendo del sistema..."); // ACTUALIZACIÓN
                default ->
                    ConsolaVista.print("Opción inválida. Ingrese un número."); // ACTUALIZACIÓN
            }
        } while (opcion != 0);
    }

    private void agregarProducto() {
        ConsolaVista.titulo("AGREGAR NUEVO PRODUCTO"); // ACTUALIZACIÓN
        System.out.print("Código: ");
        String codigo = scanner.nextLine();

        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();

        System.out.print("Descripción: ");
        String descripcion = scanner.nextLine();

        double precio = leerDouble("Precio: ");
        int stock = leerEntero("Cantidad en stock: ");

        try {
            // ACTUALIZACIÓN: se delega la creación al controlador
            String msg = controlador.crearProducto(new Producto(codigo, nombre, descripcion, precio, stock)); // ACTUALIZACIÓN
            ConsolaVista.print(msg); // ACTUALIZACIÓN
        } catch (IllegalArgumentException e) {
            ConsolaVista.print("Error al crear el producto: " + e.getMessage()); // ACTUALIZACIÓN
        }
    }

    private void eliminarProducto() {
        ConsolaVista.titulo("ELIMINAR PRODUCTO"); // ACTUALIZACIÓN
        System.out.print("Ingrese el código del producto a eliminar: ");
        String codigo = scanner.nextLine();
        ConsolaVista.print(controlador.eliminarProducto(codigo)); // ACTUALIZACIÓN
    }

    private void buscarPorCodigo() {
        ConsolaVista.titulo("BUSCAR PRODUCTO POR CÓDIGO"); // ACTUALIZACIÓN
        System.out.print("Ingrese el código: ");
        String codigo = scanner.nextLine();

        var producto = controlador.buscarPorCodigo(codigo); // ACTUALIZACIÓN
        if (producto != null) {
            ConsolaVista.print("\nProducto encontrado:"); // ACTUALIZACIÓN
            ConsolaVista.mostrarProducto(producto); // ACTUALIZACIÓN
        } else {
            ConsolaVista.print("Producto no encontrado."); // ACTUALIZACIÓN
        }
    }

    private void buscarPorNombre() {
        ConsolaVista.titulo("BUSCAR PRODUCTOS POR NOMBRE"); // ACTUALIZACIÓN
        System.out.print("Ingrese el nombre a buscar: ");
        String nombre = scanner.nextLine();

        List<Producto> resultados = controlador.buscarPorNombre(nombre); // ACTUALIZACIÓN
        ConsolaVista.mostrarLista(resultados); // ACTUALIZACIÓN
    }

    private void listarProductos() {
        ConsolaVista.titulo("LISTA DE PRODUCTOS"); // ACTUALIZACIÓN
        ConsolaVista.mostrarLista(controlador.listar()); // ACTUALIZACIÓN
    }

    private void generarInforme() {
        ConsolaVista.mostrarInforme(controlador.informe()); // ACTUALIZACIÓN
    }

    private void actualizarProducto() {
        ConsolaVista.titulo("ACTUALIZAR PRODUCTO"); // ACTUALIZACIÓN
        String codigo = leerNoVacio("Código del producto a actualizar: ");

        var existente = controlador.buscarPorCodigo(codigo); // ACTUALIZACIÓN
        if (existente == null) {
            ConsolaVista.print("No existe un producto con código " + codigo); // ACTUALIZACIÓN
            return;
        }

        ConsolaVista.print("\nEstado actual:"); // ACTUALIZACIÓN
        ConsolaVista.mostrarProducto(existente); // ACTUALIZACIÓN

        int op;
        do {
            System.out.println("\n¿Qué desea actualizar?");
            System.out.println("1. Precio");
            System.out.println("2. Ajuste manual de Stock"); // ACTUALIZACIÓN TEXTO
            System.out.println("3. Nombre");
            System.out.println("4. Descripcion");
            System.out.println("5. Stock mínimo"); // ACTUALIZACIÓN
            System.out.println("6. Capacidad máxima"); // ACTUALIZACIÓN
            System.out.println("0. Volver");
            op = leerEntero("Opción: ");

            try {
                switch (op) {
                    case 1 -> {
                        double nuevoPrecio = leerDouble("Nuevo precio: ");
                        ConsolaVista.print(controlador.actualizarPrecio(codigo, nuevoPrecio)); // ACTUALIZACIÓN
                    }
                    case 2 -> { // ACTUALIZACIÓN: llama a ajuste manual
                        int nuevoStock = leerEntero("Nuevo stock (>=0): ");
                        ConsolaVista.print(controlador.registrarAjusteManual(codigo, nuevoStock)); // ACTUALIZACIÓN
                    }
                    case 3 -> {
                        String nuevoNombre = leerNoVacio("Nuevo nombre: ");
                        ConsolaVista.print(controlador.actualizarNombre(codigo, nuevoNombre)); // ACTUALIZACIÓN
                    }
                    case 4 -> {
                        String nuevaDescripcion = leerNoVacio("Nueva descripcion: ");
                        ConsolaVista.print(controlador.actualizarDescripcion(codigo, nuevaDescripcion)); // ACTUALIZACIÓN
                    }
                    case 5 -> {
                        int v = leerEntero("Nuevo stock mínimo: ");
                        ConsolaVista.print(controlador.actualizarStockMinimo(codigo, v)); // ACTUALIZACIÓN
                    }   
                    case 6 -> {
                        int v = leerEntero("Nueva capacidad máxima (>0): ");
                        ConsolaVista.print(controlador.actualizarCapacidadMaxima(codigo, v)); // ACTUALIZACIÓN
                    } 
                    case 0 ->
                        ConsolaVista.print("Volviendo al menú principal..."); // ACTUALIZACIÓN
                    default ->
                        ConsolaVista.print("Opción no válida."); // ACTUALIZACIÓN
                }
            } catch (IllegalArgumentException e) {
                ConsolaVista.print("Error: " + e.getMessage()); // ACTUALIZACIÓN
            }
        } while (op != 0);
    }

    private void exportarCSV() { // ACTUALIZACIÓN: lógica antes embebida en el switch; ahora está aislada en este método
        String ruta = leerNoVacio("Ruta destino CSV (p.ej. inventario.csv): ");
        ConsolaVista.print(controlador.exportarCSV(java.nio.file.Path.of(ruta))); // ACTUALIZACIÓN
    }

    private void importarCSV() { // ACTUALIZACIÓN: lógica antes embebida en el switch; ahora está aislada en este método
        String ruta = leerNoVacio("Ruta origen CSV (p.ej. inventario.csv): ");
        ConsolaVista.print(controlador.importarCSV(java.nio.file.Path.of(ruta))); // ACTUALIZACIÓN
    }
    
    private void registrarCompra() { // ACTUALIZACIÓN
        ConsolaVista.titulo("REGISTRAR COMPRA");
        String codigo = leerNoVacio("Código: ");
        int cantidad = leerEntero("Cantidad (>0): ");
        ConsolaVista.print(controlador.registrarCompra(codigo, cantidad));
    }

    private void registrarVenta() { // ACTUALIZACIÓN
        ConsolaVista.titulo("REGISTRAR VENTA");
        String codigo = leerNoVacio("Código: ");
        int cantidad = leerEntero("Cantidad (>0): ");
        ConsolaVista.print(controlador.registrarVenta(codigo, cantidad));
    }

    private void registrarDevolucion() { // ACTUALIZACIÓN
        ConsolaVista.titulo("REGISTRAR DEVOLUCIÓN");
        String codigo = leerNoVacio("Código: ");
        int cantidad = leerEntero("Cantidad (>0): ");
        ConsolaVista.print(controlador.registrarDevolucion(codigo, cantidad));
    }

    private void verMovimientos() { // ACTUALIZACIÓN
        ConsolaVista.titulo("BITÁCORA DE MOVIMIENTOS");
        ConsolaVista.mostrarMovimientos(controlador.listarMovimientos());
    }

    // ====== utilidades de lectura (por ahora las dejamos aquí) ======
    private int leerEntero(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                ConsolaVista.print("Ingrese un entero válido."); // ACTUALIZACIÓN: salida por la vista
            }
        }
    }

    private double leerDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                ConsolaVista.print("Ingrese un número válido."); // ACTUALIZACIÓN: salida por la vista
            }
        }
    }

    private String leerNoVacio(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine();
            if (s != null && !s.isBlank()) {
                return s.trim();
            }
            ConsolaVista.print("El valor no puede estar vacío."); // ACTUALIZACIÓN: salida por la vista
        }
    }
}
