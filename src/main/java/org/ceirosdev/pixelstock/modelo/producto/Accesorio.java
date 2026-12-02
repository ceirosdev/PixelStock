package org.ceirosdev.pixelstock.modelo.producto;

import java.math.BigDecimal;

public class Accesorio extends Producto implements Devolvible {

  private static final long serialVersionUID = 1L;

  private final String compatibilidad;

  public Accesorio(
      String sku,
      String nombre,
      BigDecimal precio,
      int umbral,
      String compatibilidad) {

    super(sku, nombre, precio, umbral);

    if (compatibilidad == null || compatibilidad.isBlank()) {
      throw new IllegalArgumentException(
          "La compatibilidad es obligatoria."
      );
    }

    this.compatibilidad = compatibilidad.trim();
  }

  public String getCompatibilidad() {
    return compatibilidad;
  }

  @Override
  public boolean aceptaDevolucion(boolean precintado, boolean sinUso) {
    return sinUso;
  }

  @Override
  public String detalle() {
    return getSku() + " | "
        + getNombre() + " | Accesorio | "
        + compatibilidad + " | "
        + getPrecio().toPlainString() + " € | "
        + getStock() + " ud.";
  }
}