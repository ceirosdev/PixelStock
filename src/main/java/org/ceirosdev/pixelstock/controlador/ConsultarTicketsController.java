package org.ceirosdev.pixelstock.controlador;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;

import org.ceirosdev.pixelstock.modelo.venta.LineaVenta;
import org.ceirosdev.pixelstock.modelo.venta.Ticket;
import org.ceirosdev.pixelstock.servicio.ServicioVentas;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ConsultarTicketsController {

  private static final int LINEAS_POR_PAGINA = 5;

  @FXML
  private TextField campoNumeroTicket;

  @FXML
  private TableView<LineaVenta> tablaLineasTicket;

  @FXML
  private TableColumn<LineaVenta, String> columnaSkuTicket;

  @FXML
  private TableColumn<LineaVenta, String> columnaNombreTicket;

  @FXML
  private TableColumn<LineaVenta, String> columnaUnidadesTicket;

  @FXML
  private TableColumn<LineaVenta, String> columnaPrecioTicket;

  @FXML
  private TableColumn<LineaVenta, String> columnaSubtotalTicket;

  @FXML
  private TableColumn<LineaVenta, String> columnaDevueltasTicket;

  @FXML
  private Pagination paginacionTicket;

  @FXML
  private Label etiquetaTotalOriginal;

  @FXML
  private Label etiquetaTotalReembolsado;

  @FXML
  private Label etiquetaTotalNeto;

  @FXML
  private Label etiquetaMensajeTicket;

  private ServicioVentas servicioVentas;

  private List<LineaVenta> lineasTicketActuales = new ArrayList<>();

  private final NumberFormat formatoEuro =
      NumberFormat.getCurrencyInstance(new Locale("es", "ES"));

  public void setServicioVentas(ServicioVentas servicioVentas) {

    if (servicioVentas == null) {
      throw new IllegalArgumentException(
          "El servicio de ventas no puede ser null."
      );
    }

    this.servicioVentas = servicioVentas;
  }

  @FXML
  private void initialize() {

    configurarTabla();
    configurarPaginacion();
    limpiarConsulta();
  }

  private void configurarTabla() {

    columnaSkuTicket.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(datos.getValue().getSku()));

    columnaNombreTicket.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(datos.getValue().getNombre()));

    columnaUnidadesTicket.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            String.valueOf(datos.getValue().getUnidades())
        ));

    columnaPrecioTicket.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            formatoEuro.format(datos.getValue().getPrecioUnitario())
        ));

    columnaSubtotalTicket.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            formatoEuro.format(datos.getValue().getSubtotal())
        ));

    columnaDevueltasTicket.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            String.valueOf(datos.getValue().getUnidadesDevueltas())
        ));
  }

  private void configurarPaginacion() {

    paginacionTicket.setPageFactory(numeroPagina -> {
      mostrarPaginaTicket(numeroPagina);
      return new Region();
    });

    actualizarPaginacion();
  }

  private void actualizarPaginacion() {

    int numeroPaginas = Math.max(
        1,
        (int) Math.ceil(
            (double) lineasTicketActuales.size()
                / LINEAS_POR_PAGINA
        )
    );

    paginacionTicket.setPageCount(numeroPaginas);
    paginacionTicket.setCurrentPageIndex(0);
    mostrarPaginaTicket(0);
  }

  private void mostrarPaginaTicket(int numeroPagina) {

    int inicio = numeroPagina * LINEAS_POR_PAGINA;

    int fin = Math.min(
        inicio + LINEAS_POR_PAGINA,
        lineasTicketActuales.size()
    );

    if (inicio >= lineasTicketActuales.size()) {
      tablaLineasTicket.getItems().clear();
      return;
    }

    tablaLineasTicket.getItems().setAll(
        lineasTicketActuales.subList(inicio, fin)
    );
  }

  @FXML
  private void consultarTicket() {

    if (servicioVentas == null) {
      etiquetaMensajeTicket.setText(
          "El servicio de ventas no está inicializado."
      );
      return;
    }

    try {

      String numeroTicket = campoNumeroTicket.getText();

      Ticket ticket = servicioVentas.buscarTicket(numeroTicket);

      lineasTicketActuales = new ArrayList<>(ticket.getLineas());

      actualizarPaginacion();

      etiquetaTotalOriginal.setText(
          "Total original: "
              + formatoEuro.format(ticket.getTotalOriginal())
      );

      etiquetaTotalReembolsado.setText(
          "Reembolsado: "
              + formatoEuro.format(ticket.getTotalReembolsado())
      );

      etiquetaTotalNeto.setText(
          "Total neto: "
              + formatoEuro.format(ticket.getTotalNeto())
      );

      etiquetaMensajeTicket.setText(
          "Ticket " + ticket.getNumero() + " consultado correctamente."
      );

    } catch (RuntimeException e) {

      limpiarConsulta();

      etiquetaMensajeTicket.setText(e.getMessage());
    }
  }

  private void limpiarConsulta() {

    lineasTicketActuales.clear();

    if (tablaLineasTicket != null) {
      tablaLineasTicket.getItems().clear();
    }

    if (etiquetaTotalOriginal != null) {
      etiquetaTotalOriginal.setText("Total original: 0,00 €");
      etiquetaTotalReembolsado.setText("Reembolsado: 0,00 €");
      etiquetaTotalNeto.setText("Total neto: 0,00 €");
    }

    if (paginacionTicket != null) {
      paginacionTicket.setPageCount(1);
      paginacionTicket.setCurrentPageIndex(0);
    }
  }
}
