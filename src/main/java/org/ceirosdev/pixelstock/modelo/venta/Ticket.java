package org.ceirosdev.pixelstock.modelo.venta;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa una venta confirmada.
 * Un ticket contiene una o más líneas de venta.
 */
public class Ticket implements Serializable {

  private static final long serialVersionUID = 1L;

  private final String numero;
  private final LocalDateTime fechaHora;
  private final List<LineaVenta> lineas;

  public Ticket(String numero, List<LineaVenta> lineas) {

    if (numero == null || numero.isBlank()) {
      throw new IllegalArgumentException(
          "El número de ticket es obligatorio."
      );
    }

    if (lineas == null || lineas.isEmpty()) {
      throw new IllegalArgumentException(
          "Un ticket debe contener al menos una línea."
      );
    }

    if (lineas.stream().anyMatch(linea -> linea == null)) {
      throw new IllegalArgumentException(
          "El ticket no puede contener líneas nulas."
      );
    }

    this.numero = numero.trim();
    this.fechaHora = LocalDateTime.now();

    // Copiamos la lista para conservar su orden
    // y evitar modificaciones externas.
    this.lineas = new ArrayList<>(lineas);
  }

  /**
   * Calcula el importe original de la venta.
   */
  public BigDecimal getTotalOriginal() {

    BigDecimal total = BigDecimal.ZERO;

    for (LineaVenta linea : lineas) {
      total = total.add(linea.getSubtotal());
    }

    return total;
  }

  /**
   * Calcula el importe total que ya se ha reembolsado.
   */
  public BigDecimal getTotalReembolsado() {

    BigDecimal total = BigDecimal.ZERO;

    for (LineaVenta linea : lineas) {
      total = total.add(linea.getImporteReembolsado());
    }

    return total;
  }

  /**
   * Calcula el importe neto después de las devoluciones.
   */
  public BigDecimal getTotalNeto() {
    return getTotalOriginal().subtract(getTotalReembolsado());
  }

  public String getNumero() {
    return numero;
  }

  public LocalDateTime getFechaHora() {
    return fechaHora;
  }

  /**
   * Devuelve las líneas en el orden de incorporación.
   */
  public List<LineaVenta> getLineas() {
    return List.copyOf(lineas);
  }
}