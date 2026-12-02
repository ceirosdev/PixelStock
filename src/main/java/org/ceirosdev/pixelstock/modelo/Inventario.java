package org.ceirosdev.pixelstock.modelo;

import org.ceirosdev.pixelstock.modelo.producto.Producto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Gestiona el catálogo de productos de PixelStock.
 * Cada producto se identifica mediante su SKU.
 */
public class Inventario implements Serializable {

  private static final long serialVersionUID = 1L;

  /*
   * TreeMap mantiene los productos ordenados por SKU.
   */
  private final Map<String, Producto> productos = new TreeMap<>();

  /**
   * Registra un producto nuevo.
   * El producto comienza con stock cero.
   */
  public void registrarProducto(Producto producto) {

    if (producto == null) {
      throw new IllegalArgumentException(
          "El producto no puede ser nulo."
      );
    }

    String sku = producto.getSku();

    if (productos.containsKey(sku)) {
      throw new IllegalArgumentException(
          "El SKU " + sku + " ya existe."
      );
    }

    productos.put(sku, producto);
  }

  /**
   * Busca un producto utilizando su SKU.
   */
  public Producto buscarProducto(String sku) {

    String skuNormalizado = normalizarSku(sku);

    Producto producto = productos.get(skuNormalizado);

    if (producto == null) {
      throw new IllegalArgumentException(
          "No existe el producto " + skuNormalizado + "."
      );
    }

    return producto;
  }

  /**
   * Repone las existencias de un producto.
   */
  public void reponerStock(String sku, int unidades) {

    Producto producto = buscarProducto(sku);

    producto.reponerStock(unidades);
  }

  /**
   * Devuelve todos los productos ordenados por SKU.
   */
  public List<Producto> listarProductos() {

    return List.copyOf(productos.values());
  }

  /**
   * Devuelve los productos cuyo stock es menor
   * o igual que su umbral.
   */
  public List<Producto> listarStockBajo() {

    List<Producto> resultado = new ArrayList<>();

    for (Producto producto : productos.values()) {

      if (producto.tieneStockBajo()) {
        resultado.add(producto);
      }
    }

    return List.copyOf(resultado);
  }

  /**
   * Devuelve el número de productos registrados.
   */
  public int getNumeroProductos() {
    return productos.size();
  }

  /**
   * Normaliza el SKU para facilitar las búsquedas.
   */
  private String normalizarSku(String sku) {

    if (sku == null || sku.isBlank()) {
      throw new IllegalArgumentException(
          "El SKU es obligatorio."
      );
    }

    return sku.trim().toUpperCase(Locale.ROOT);
  }
}