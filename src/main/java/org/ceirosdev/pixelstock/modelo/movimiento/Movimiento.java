package org.ceirosdev.pixelstock.modelo.movimiento;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Representa una operación realizada sobre el stock de un producto.
 */
public class Movimiento implements Serializable {

  private static final long serialVersionUID = 1L;

  private final LocalDateTime fechaHora;
  private final String sku;
  private final TipoMovimiento tipo;
  private final int cantidad;
  private final int stockResultante;
  private final String referenciaTicket;

  public Movimiento(
      String sku,
      TipoMovimiento tipo,
      int cantidad,
      int stockResultante,
      String referenciaTicket) {

    this.fechaHora = LocalDateTime.now();
    this.sku = validarSku(sku);
    this.tipo = validarTipo(tipo);
    this.cantidad = validarCantidad(cantidad);
    this.stockResultante = validarStock(stockResultante);
    this.referenciaTicket = validarReferencia(
        tipo,
        referenciaTicket
    );
  }

  private String validarSku(String sku) {

    if (sku == null || sku.isBlank()) {
      throw new IllegalArgumentException(
          "El SKU del movimiento es obligatorio."
      );
    }

    String normalizado = sku.trim().toUpperCase(Locale.ROOT);

    if (!normalizado.matches("[A-Z0-9-]{3,12}")) {
      throw new IllegalArgumentException(
          "El SKU del movimiento no tiene un formato válido."
      );
    }

    return normalizado;
  }

  private TipoMovimiento validarTipo(TipoMovimiento tipo) {

    if (tipo == null) {
      throw new IllegalArgumentException(
          "El tipo de movimiento es obligatorio."
      );
    }

    return tipo;
  }

  private int validarCantidad(int cantidad) {

    if (cantidad <= 0) {
      throw new IllegalArgumentException(
          "La cantidad del movimiento debe ser mayor que cero."
      );
    }

    return cantidad;
  }

  private int validarStock(int stockResultante) {

    if (stockResultante < 0) {
      throw new IllegalArgumentException(
          "El stock resultante no puede ser negativo."
      );
    }

    return stockResultante;
  }

  private String validarReferencia(
      TipoMovimiento tipo,
      String referenciaTicket) {

    if (tipo == TipoMovimiento.ENTRADA) {
      return referenciaTicket == null
          || referenciaTicket.isBlank()
          ? null
          : referenciaTicket.trim();
    }

    if (referenciaTicket == null || referenciaTicket.isBlank()) {
      throw new IllegalArgumentException(
          "Este movimiento necesita una referencia de ticket."
      );
    }

    return referenciaTicket.trim();
  }

  public LocalDateTime getFechaHora() {
    return fechaHora;
  }

  public String getSku() {
    return sku;
  }

  public TipoMovimiento getTipo() {
    return tipo;
  }

  public int getCantidad() {
    return cantidad;
  }

  public int getStockResultante() {
    return stockResultante;
  }

  public String getReferenciaTicket() {
    return referenciaTicket;
  }
}