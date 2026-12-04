
package org.ceirosdev.pixelstock.servicio;

import org.ceirosdev.pixelstock.modelo.Tienda;
import org.ceirosdev.pixelstock.modelo.producto.Producto;
import org.ceirosdev.pixelstock.modelo.movimiento.Movimiento;
import java.util.Locale;

import java.util.List;

public class ServicioInventario {

  private final Tienda tienda;

  public ServicioInventario(Tienda tienda) {
    if (tienda == null) {
      throw new IllegalArgumentException(
          "La tienda no puede ser nula."
      );
    }

    this.tienda = tienda;
  }

  /**
   * Devuelve todos los productos ordenados por SKU.
   */
  public List<Producto> listarProductos() {
    return tienda.getInventario().listarProductos();
  }

  /**
   * Devuelve los productos cuyo stock está en el umbral
   * o por debajo de él.
   */
  public List<Producto> listarStockBajo() {
    return tienda.getInventario().listarStockBajo();
  }

  /**
   * Busca un producto utilizando su SKU.
   */
  public Producto buscarProducto(String sku) {
    return tienda.getInventario().buscarProducto(sku);
  }

  /**
   * Registra un producto nuevo en la tienda.
   */
  public void registrarProducto(Producto producto) {
    tienda.registrarProducto(producto);
  }

  /**
   * Añade unidades al stock de un producto.
   */
  public void reponerStock(String sku, int unidades) {
    tienda.reponerStock(sku, unidades);
  }

  public List<Movimiento> listarMovimientosPorSku(String sku) {
    if (sku == null || sku.isBlank()) {
      throw new IllegalArgumentException(
          "Debes introducir un SKU."
      );
    }

    String skuBuscado = sku.trim().toUpperCase(Locale.ROOT);

    return tienda.getMovimientos().stream()
        .filter(movimiento ->
            movimiento.getSku().equalsIgnoreCase(skuBuscado))
        .toList();
  }

  /**
   * Devuelve todos los movimientos registrados.
   */
  public List<Movimiento> listarMovimientos() {
    return List.copyOf(tienda.getMovimientos());
  }
}
