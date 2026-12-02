package org.ceirosdev.pixelstock.modelo;

import org.ceirosdev.pixelstock.modelo.movimiento.Movimiento;
import org.ceirosdev.pixelstock.modelo.movimiento.TipoMovimiento;
import org.ceirosdev.pixelstock.modelo.producto.Producto;
import org.ceirosdev.pixelstock.modelo.venta.LineaVenta;
import org.ceirosdev.pixelstock.modelo.venta.Ticket;
import org.ceirosdev.pixelstock.modelo.producto.Devolvible;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class Tienda implements Serializable {

  private static final long serialVersionUID = 1L;

  private final Inventario inventario;
  private final List<Ticket> tickets;
  private final List<Movimiento> movimientos;
  private int siguienteNumeroTicket;

  public Tienda() {
    this.inventario = new Inventario();
    this.tickets = new ArrayList<>();
    this.movimientos = new ArrayList<>();
    this.siguienteNumeroTicket = 1;
  }

  public Inventario getInventario() {
    return inventario;
  }

  public List<Ticket> getTickets() {
    return List.copyOf(tickets);
  }

  public List<Movimiento> getMovimientos() {
    return List.copyOf(movimientos);
  }

  public void registrarProducto(Producto producto) {
    inventario.registrarProducto(producto);
  }

  public void reponerStock(String sku, int unidades) {
    Producto producto = inventario.buscarProducto(sku);

    inventario.reponerStock(sku, unidades);

    movimientos.add(new Movimiento(
        producto.getSku(),
        TipoMovimiento.ENTRADA,
        unidades,
        producto.getStock(),
        null
    ));
  }

  public Ticket vender(List<LineaVenta> lineasVenta) {
    if (lineasVenta == null || lineasVenta.isEmpty()) {
      throw new IllegalArgumentException(
          "La venta debe contener al menos un producto."
      );
    }

    // Acumulamos las unidades de cada SKU conservando el orden.
    LinkedHashMap<String, LineaVenta> lineasAcumuladas =
        new LinkedHashMap<>();

    for (LineaVenta linea : lineasVenta) {
      if (linea == null) {
        throw new IllegalArgumentException(
            "La venta contiene una línea nula."
        );
      }

      String sku = linea.getSku().trim().toUpperCase(Locale.ROOT);

      Producto producto = inventario.buscarProducto(sku);

      LineaVenta existente = lineasAcumuladas.get(sku);

      if (existente == null) {
        lineasAcumuladas.put(
            sku,
            new LineaVenta(
                producto.getSku(),
                producto.getNombre(),
                linea.getUnidades(),
                producto.getPrecio()
            )
        );
      } else {
        int unidadesAcumuladas;

        try {
          unidadesAcumuladas = Math.addExact(
              existente.getUnidades(),
              linea.getUnidades()
          );
        } catch (ArithmeticException e) {
          throw new IllegalArgumentException(
              "La cantidad solicitada es demasiado grande."
          );
        }

        lineasAcumuladas.put(
            sku,
            new LineaVenta(
                producto.getSku(),
                producto.getNombre(),
                unidadesAcumuladas,
                producto.getPrecio()
            )
        );
      }
    }

    // Comprobamos el stock de todas las líneas acumuladas.
    for (LineaVenta linea : lineasAcumuladas.values()) {
      Producto producto = inventario.buscarProducto(linea.getSku());

      if (linea.getUnidades() > producto.getStock()) {
        throw new IllegalStateException(
            "Stock insuficiente para " + producto.getSku()
                + ". Disponible: " + producto.getStock() + " ud."
        );
      }
    }

    // Solo después de validar toda la venta generamos el ticket.
    List<LineaVenta> lineasFinales =
        new ArrayList<>(lineasAcumuladas.values());

    String numeroTicket = String.format(
        "V%04d",
        siguienteNumeroTicket
    );

    Ticket ticket = new Ticket(numeroTicket, lineasFinales);

    // Descontamos las existencias y registramos los movimientos.
    for (LineaVenta linea : ticket.getLineas()) {
      Producto producto = inventario.buscarProducto(linea.getSku());

      producto.retirarStock(linea.getUnidades());

      movimientos.add(new Movimiento(
          producto.getSku(),
          TipoMovimiento.SALIDA,
          linea.getUnidades(),
          producto.getStock(),
          numeroTicket
      ));
    }

    tickets.add(ticket);
    siguienteNumeroTicket++;

    return ticket;
  }

  public BigDecimal devolver(
      String numeroTicket,
      String sku,
      int unidades,
      boolean precintado,
      boolean sinUso) {

    if (numeroTicket == null || numeroTicket.isBlank()) {
      throw new IllegalArgumentException("El número de ticket es obligatorio.");
    }

    if (unidades <= 0) {
      throw new IllegalArgumentException(
          "Las unidades deben ser mayores que cero."
      );
    }

    // Buscamos el ticket.
    Ticket ticketEncontrado = null;

    for (Ticket ticket : tickets) {
      if (ticket.getNumero().equalsIgnoreCase(numeroTicket.trim())) {
        ticketEncontrado = ticket;
        break;
      }
    }

    if (ticketEncontrado == null) {
      throw new IllegalArgumentException(
          "No existe el ticket " + numeroTicket + "."
      );
    }

    // Buscamos el producto en el inventario.
    Producto producto = inventario.buscarProducto(sku);

    // Buscamos la línea correspondiente dentro del ticket.
    String skuNormalizado = sku.trim().toUpperCase(Locale.ROOT);
    LineaVenta lineaEncontrada = null;

    for (LineaVenta linea : ticketEncontrado.getLineas()) {
      if (linea.getSku().equals(skuNormalizado)) {
        lineaEncontrada = linea;
        break;
      }
    }

    if (lineaEncontrada == null) {
      throw new IllegalArgumentException(
          "El producto no aparece en ese ticket."
      );
    }

    // Comprobamos las unidades que todavía se pueden devolver.
    int pendientes = lineaEncontrada.getUnidadesPendientes();

    if (unidades > pendientes) {
      throw new IllegalStateException(
          "Solo quedan " + pendientes + " ud. por devolver en esa línea."
      );
    }

    // Los códigos digitales no admiten devoluciones.
    if (!(producto instanceof Devolvible devolvible)) {
      throw new IllegalStateException(
          "Los códigos digitales no admiten devolución."
      );
    }

    // Comprobamos la condición del producto.
    if (!devolvible.aceptaDevolucion(precintado, sinUso)) {
      throw new IllegalStateException(
          "El producto no cumple las condiciones de devolución."
      );
    }

    // Comprobamos que el stock puede aumentar sin superar Integer.MAX_VALUE.
    try {
      Math.addExact(producto.getStock(), unidades);
    } catch (ArithmeticException e) {
      throw new IllegalStateException(
          "La devolución supera la capacidad máxima del stock."
      );
    }

    // Calculamos el reembolso usando el precio histórico del ticket.
    BigDecimal reembolso = lineaEncontrada.getPrecioUnitario()
        .multiply(BigDecimal.valueOf(unidades));

    // Aplicamos la devolución.
    lineaEncontrada.registrarDevolucion(unidades);
    producto.reponerStock(unidades);

    // Registramos el movimiento.
    movimientos.add(new Movimiento(
        producto.getSku(),
        TipoMovimiento.DEVOLUCION,
        unidades,
        producto.getStock(),
        ticketEncontrado.getNumero()
    ));

    return reembolso;
  }

  public BigDecimal getTotalVentas() {
    BigDecimal total = BigDecimal.ZERO;

    for (Ticket ticket : tickets) {
      total = total.add(ticket.getTotalOriginal());
    }

    return total;
  }

  public BigDecimal getTotalReembolsado() {
    BigDecimal total = BigDecimal.ZERO;

    for (Ticket ticket : tickets) {
      total = total.add(ticket.getTotalReembolsado());
    }

    return total;
  }

  public BigDecimal getTotalNeto() {
    return getTotalVentas().subtract(getTotalReembolsado());
  }
}