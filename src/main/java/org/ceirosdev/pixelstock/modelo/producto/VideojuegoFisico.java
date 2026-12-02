package org.ceirosdev.pixelstock.modelo.producto;

import java.math.BigDecimal;

public class VideojuegoFisico extends Producto implements Devolvible {

  private static final long serialVersionUID = 1L;

  private final String plataforma;

  public VideojuegoFisico(
      String sku,
      String nombre,
      BigDecimal precio,
      int umbral,
      String plataforma) {

    super(sku, nombre, precio, umbral);

    if (plataforma == null || plataforma.isBlank()) {
      throw new IllegalArgumentException(
          "La plataforma es obligatoria."
      );
    }

    this.plataforma = plataforma.trim();
  }

  public String getPlataforma() {
    return plataforma;
  }

  @Override
  public boolean aceptaDevolucion(boolean precintado, boolean sinUso) {
    return precintado;
  }

  @Override
  public String detalle() {
    return getSku() + " | "
        + getNombre() + " | Físico | "
        + plataforma + " | "
        + getPrecio().toPlainString() + " € | "
        + getStock() + " ud.";
  }
}