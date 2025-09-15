package cl.henriquez.gestioninventario.modelo;

public class Producto {

    private String codigo;
    private String nombre;
    private String descripcion;
    private double precio;
    private int cantidadStock;

    // ACTUALIZACIÓN: nuevos campos para alertas
    private int stockMinimo = 0; // ACTUALIZACIÓN
    private int capacidadMaxima = Integer.MAX_VALUE; // ACTUALIZACIÓN ilimitado por defecto

    public Producto(String codigo, String nombre, String descripcion, double precio, int cantidadStock) {
        setCodigo(codigo); // valida null/vacío
        setNombre(nombre);
        setDescripcion(descripcion);
        setPrecio(precio); // valida negativos
        setCantidadStock(cantidadStock);
    }

    // ACTUALIZACIÓN: constructor con umbrales
    public Producto(String codigo, String nombre, String descripcion,
            double precio, int cantidadStock, int stockMinimo, int capacidadMaxima) { // ACTUALIZACIÓN
        this(codigo, nombre, descripcion, precio, cantidadStock); // ACTUALIZACIÓN
        setStockMinimo(stockMinimo); // ACTUALIZACIÓN
        setCapacidadMaxima(capacidadMaxima); // ACTUALIZACIÓN
    }

    public String getCodigo() {
        return codigo;
    }

    public final void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código inválido");
        }
        this.codigo = codigo.trim().toUpperCase(); // ACTUALIZACIÓN: normalizamos
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public final void setPrecio(double precio) {
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        this.precio = precio;
    }

    public int getCantidadStock() {
        return cantidadStock;
    }

    public final void setCantidadStock(int cantidadStock) {
        if (cantidadStock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.cantidadStock = cantidadStock;
    }

    // ===== ACTUALIZACIÓN: getters/setters de umbrales =====
    public int getStockMinimo() { // ACTUALIZACIÓN
        return stockMinimo;
    } 

    public final void setStockMinimo(int stockMinimo) { // ACTUALIZACIÓN
        if (stockMinimo < 0) {
            throw new IllegalArgumentException("Stock mínimo no puede ser negativo");
        }
        this.stockMinimo = stockMinimo;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima; // ACTUALIZACIÓN
    }         

    public final void setCapacidadMaxima(int capacidadMaxima) { // ACTUALIZACIÓN
        if (capacidadMaxima <= 0) {
            throw new IllegalArgumentException("Capacidad máxima debe ser > 0");
        }
        this.capacidadMaxima = capacidadMaxima;
    }

    public void actualizarPrecio(double nuevoPrecio) {
        setPrecio(nuevoPrecio);
    }

    public String obtenerDescripcionDetallada() {
        return "Código: " + codigo
                + "\nNombre: " + nombre
                + "\nDescripción: " + descripcion
                + "\nPrecio: $" + precio
                + "\nStock: " + cantidadStock
                + "\nStock mínimo: " + stockMinimo // ACTUALIZACIÓN
                + "\nCapacidad máx.: " + (capacidadMaxima == Integer.MAX_VALUE ? "Ilimitada" : capacidadMaxima); // ACTUALIZACIÓN
    }
    
}
