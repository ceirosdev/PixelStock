
package org.ceirosdev.pixelstock.modelo.producto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Locale;

public abstract class Producto implements Serializable {

  private static final long serialVersionUID = 1L;

  private final String sku;
  private final String nombre;
  private final BigDecimal precio;
  private int stock;
  private final int umbral;

  protected Producto(String sku, String nombre,
                     BigDecimal precio, int umbral) {

    this.sku = validarSku(sku);
    this.nombre = validarNombre(nombre);
    this.precio = validarPrecio(precio);
    this.umbral = validarUmbral(umbral);

    // Todo producto comienza con stock cero.
    this.stock = 0;
  }

  // -------------------------
  // Validaciones
  // -------------------------

  private String validarSku(String sku) {

    if (sku == null || sku.isBlank()) {
      throw new IllegalArgumentException(
          "El SKU es obligatorio."
      );
    }

    String skuNormalizado = sku.trim().toUpperCase(Locale.ROOT);

    if (!skuNormalizado.matches("[A-Z0-9-]{3,12}")) {
      throw new IllegalArgumentException(
          "El SKU debe tener entre 3 y 12 caracteres: letras, números o guiones."
      );
    }

    return skuNormalizado;
  }

  private String validarNombre(String nombre) {

    if (nombre == null || nombre.isBlank()) {
      throw new IllegalArgumentException(
          "El nombre del producto es obligatorio."
      );
    }

    return nombre.trim();
  }

  private BigDecimal validarPrecio(BigDecimal precio) {

    if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException(
          "El precio debe ser mayor que cero."
      );
    }

    if (precio.stripTrailingZeros().scale() > 2) {
      throw new IllegalArgumentException(
          "El precio admite como máximo dos decimales."
      );
    }

    return precio;
  }

  private int validarUmbral(int umbral) {

    if (umbral < 0) {
      throw new IllegalArgumentException(
          "El umbral no puede ser negativo."
      );
    }

    return umbral;
  }

  // -------------------------
  // Gestión del stock
  // -------------------------

  public void reponerStock(int unidades) {

    if (unidades <= 0) {
      throw new IllegalArgumentException(
          "Las unidades deben ser mayores que cero."
      );
    }

    // Comprueba que el resultado no supere Integer.MAX_VALUE.
    this.stock = Math.addExact(this.stock, unidades);
  }

  public void retirarStock(int unidades) {

    if (unidades <= 0) {
      throw new IllegalArgumentException(
          "Las unidades deben ser mayores que cero."
      );
    }

    if (unidades > stock) {
      throw new IllegalStateException(
          "Stock insuficiente. Disponible: " + stock
      );
    }

    this.stock -= unidades;
  }

  public boolean tieneStockBajo() {
    return stock <= umbral;
  }

  // -------------------------
  // Getters
  // -------------------------

  public String getSku() {
    return sku;
  }

  public String getNombre() {
    return nombre;
  }

  public BigDecimal getPrecio() {
    return precio;
  }

  public int getStock() {
    return stock;
  }

  public int getUmbral() {
    return umbral;
  }

  // -------------------------
  // Método abstracto
  // -------------------------

  public abstract String detalle();
}
