package cl.henriquez.gestioninventario.modelo;

import java.time.LocalDateTime;

public final class Movimiento { // ACTUALIZACIÓN
    private final LocalDateTime fechaHora;
    private final String codigoProducto;
    private final MovimientoTipo tipo;
    private final int cantidad; // compra/devolución: +; venta: -; ajuste: delta (nuevo-antes)
    private final int stockAntes;
    private final int stockDespues;

    public Movimiento(LocalDateTime fechaHora, String codigoProducto,
                      MovimientoTipo tipo, int cantidad, int stockAntes, int stockDespues) {
        
        this.fechaHora = fechaHora;
        this.codigoProducto = codigoProducto;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.stockAntes = stockAntes;
        this.stockDespues = stockDespues;
    }

    public LocalDateTime getFechaHora() { return fechaHora; }
    
    public String getCodigoProducto() { return codigoProducto; }
    
    public MovimientoTipo getTipo() { return tipo; }
    
    public int getCantidad() { return cantidad; }
    
    public int getStockAntes() { return stockAntes; }
    
    public int getStockDespues() { return stockDespues; }
    
}
