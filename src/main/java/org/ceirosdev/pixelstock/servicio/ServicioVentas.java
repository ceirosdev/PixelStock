
package org.ceirosdev.pixelstock.servicio;

import org.ceirosdev.pixelstock.modelo.Tienda;
import org.ceirosdev.pixelstock.modelo.producto.Producto;
import org.ceirosdev.pixelstock.modelo.venta.LineaVenta;
import org.ceirosdev.pixelstock.modelo.venta.Ticket;

import java.math.BigDecimal;
import java.util.List;

public class ServicioVentas {

  private final Tienda tienda;

  public ServicioVentas(Tienda tienda) {
    if (tienda == null) {
      throw new IllegalArgumentException("La tienda no puede ser nula.");
    }

    this.tienda = tienda;
  }

  public List<Producto> listarProductos() {
    return tienda.getInventario().listarProductos();
  }

  public Producto buscarProducto(String sku) {
    return tienda.getInventario().buscarProducto(sku);
  }

  public Ticket registrarVenta(List<LineaVenta> lineasVenta) {
    return tienda.vender(lineasVenta);
  }

  // Devuelve todos los tickets registrados.
  public List<Ticket> listarTickets() {
    return List.copyOf(tienda.getTickets());
  }

  // Busca un ticket por su número.
  public Ticket buscarTicket(String numero) {
    if (numero == null || numero.isBlank()) {
      throw new IllegalArgumentException(
          "Debes introducir un número de ticket."
      );
    }

    String numeroBuscado = numero.trim();

    return tienda.getTickets().stream()
        .filter(ticket -> ticket.getNumero().equalsIgnoreCase(numeroBuscado))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException(
            "No existe el ticket " + numeroBuscado + "."
        ));
  }

  public BigDecimal registrarDevolucion(
      String numeroTicket,
      String sku,
      int unidades,
      boolean precintado,
      boolean sinUso) {

    return tienda.devolver(
        numeroTicket,
        sku,
        unidades,
        precintado,
        sinUso
    );
  }
}