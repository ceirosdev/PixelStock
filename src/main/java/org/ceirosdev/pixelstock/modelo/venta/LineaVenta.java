package org.ceirosdev.pixelstock.modelo.venta;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Locale;

/**
 * Representa una línea de producto dentro de un ticket.
 * Conserva el precio aplicado en el momento de la venta.
 */
public class LineaVenta implements Serializable {

  private static final long serialVersionUID = 1L;

  private final String sku;
  private final String nombre;
  private final int unidades;
  private final BigDecimal precioUnitario;
  private int unidadesDevueltas;

  public LineaVenta(
      String sku,
      String nombre,
      int unidades,
      BigDecimal precioUnitario) {

    this.sku = validarSku(sku);
    this.nombre = validarNombre(nombre);
    this.unidades = validarUnidades(unidades);
    this.precioUnitario = validarPrecio(precioUnitario);
    this.unidadesDevueltas = 0;
  }

  private String validarSku(String sku) {

    if (sku == null || sku.isBlank()) {
      throw new IllegalArgumentException(
          "El SKU de la línea es obligatorio."
      );
    }

    String normalizado = sku.trim().toUpperCase(Locale.ROOT);

    if (!normalizado.matches("[A-Z0-9-]{3,12}")) {
      throw new IllegalArgumentException(
          "El SKU de la línea no tiene un formato válido."
      );
    }

    return normalizado;
  }

  private String validarNombre(String nombre) {

    if (nombre == null || nombre.isBlank()) {
      throw new IllegalArgumentException(
          "El nombre del producto es obligatorio."
      );
    }

    return nombre.trim();
  }

  private int validarUnidades(int unidades) {

    if (unidades <= 0) {
      throw new IllegalArgumentException(
          "Las unidades deben ser mayores que cero."
      );
    }

    return unidades;
  }

  private BigDecimal validarPrecio(BigDecimal precio) {

    if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException(
          "El precio unitario debe ser mayor que cero."
      );
    }

    if (precio.stripTrailingZeros().scale() > 2) {
      throw new IllegalArgumentException(
          "El precio admite como máximo dos decimales."
      );
    }

    return precio;
  }

  /**
   * Registra unidades devueltas sin superar las pendientes.
   */
  public void registrarDevolucion(int unidades) {

    if (unidades <= 0) {
      throw new IllegalArgumentException(
          "Las unidades a devolver deben ser mayores que cero."
      );
    }

    int pendientes = getUnidadesPendientes();

    if (unidades > pendientes) {
      throw new IllegalStateException(
          "Solo quedan " + pendientes
              + " ud. por devolver en esa línea."
      );
    }

    this.unidadesDevueltas += unidades;
  }

  public int getUnidadesPendientes() {
    return unidades - unidadesDevueltas;
  }

  public BigDecimal getSubtotal() {
    return precioUnitario.multiply(BigDecimal.valueOf(unidades));
  }

  public BigDecimal getImporteReembolsado() {
    return precioUnitario.multiply(
        BigDecimal.valueOf(unidadesDevueltas)
    );
  }

  public String getSku() {
    return sku;
  }

  public String getNombre() {
    return nombre;
  }

  public int getUnidades() {
    return unidades;
  }

  public BigDecimal getPrecioUnitario() {
    return precioUnitario;
  }

  public int getUnidadesDevueltas() {
    return unidadesDevueltas;
  }
}