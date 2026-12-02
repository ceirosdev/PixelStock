package org.ceirosdev.pixelstock.modelo.producto;

import java.math.BigDecimal;

public class CodigoDigital extends Producto {

  private static final long serialVersionUID = 1L;

  private final String plataformaCanje;

  public CodigoDigital(
      String sku,
      String nombre,
      BigDecimal precio,
      int umbral,
      String plataformaCanje) {

    super(sku, nombre, precio, umbral);

    if (plataformaCanje == null || plataformaCanje.isBlank()) {
      throw new IllegalArgumentException(
          "La plataforma de canje es obligatoria."
      );
    }

    this.plataformaCanje = plataformaCanje.trim();
  }

  public String getPlataformaCanje() {
    return plataformaCanje;
  }

  @Override
  public String detalle() {
    return getSku() + " | "
        + getNombre() + " | Digital | "
        + plataformaCanje + " | "
        + getPrecio().toPlainString() + " € | "
        + getStock() + " ud.";
  }
}