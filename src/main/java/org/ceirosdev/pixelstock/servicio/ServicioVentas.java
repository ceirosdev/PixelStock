package org.ceirosdev.pixelstock.servicio;

import org.ceirosdev.pixelstock.modelo.Tienda;
import org.ceirosdev.pixelstock.modelo.producto.Producto;
import org.ceirosdev.pixelstock.modelo.venta.LineaVenta;
import org.ceirosdev.pixelstock.modelo.venta.Ticket;

import java.util.List;

public class ServicioVentas {

  private final Tienda tienda;

  public ServicioVentas(Tienda tienda) {
    if (tienda == null) {
      throw new IllegalArgumentException(
          "La tienda no puede ser nula."
      );
    }

    this.tienda = tienda;
  }

  /**
   * Devuelve los productos registrados en el inventario.
   */
  public List<Producto> listarProductos() {
    return tienda.getInventario().listarProductos();
  }

  /**
   * Busca un producto por su SKU.
   */
  public Producto buscarProducto(String sku) {
    return tienda.getInventario().buscarProducto(sku);
  }

  /**
   * Registra una venta y devuelve el ticket generado.
   */
  public Ticket registrarVenta(List<LineaVenta> lineasVenta) {
    return tienda.vender(lineasVenta);
  }
}