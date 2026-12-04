package org.ceirosdev.pixelstock.controlador;

import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;

import org.ceirosdev.pixelstock.modelo.movimiento.Movimiento;
import org.ceirosdev.pixelstock.servicio.ServicioInventario;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class MovimientosController {

  private static final int MOVIMIENTOS_POR_PAGINA = 5;

  private static final DateTimeFormatter FORMATO_FECHA =
      DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

  @FXML
  private TextField campoSku;

  @FXML
  private Label etiquetaMensaje;

  @FXML
  private TableView<Movimiento> tablaMovimientos;

  @FXML
  private TableColumn<Movimiento, String> columnaFecha;

  @FXML
  private TableColumn<Movimiento, String> columnaTipo;

  @FXML
  private TableColumn<Movimiento, Number> columnaCantidad;

  @FXML
  private TableColumn<Movimiento, Number> columnaStockResultante;

  @FXML
  private TableColumn<Movimiento, String> columnaTicket;

  @FXML
  private Pagination paginacionMovimientos;

  private ServicioInventario servicioInventario;

  private List<Movimiento> movimientosActuales = List.of();

  @FXML
  private void initialize() {
    configurarTabla();
    configurarPaginacion();

    tablaMovimientos.setPlaceholder(
        new Label("No hay movimientos para mostrar.")
    );
  }

  public void setServicioInventario(
      ServicioInventario servicioInventario) {

    if (servicioInventario == null) {
      throw new IllegalArgumentException(
          "El servicio de inventario no puede ser nulo."
      );
    }

    this.servicioInventario = servicioInventario;
  }

  private void configurarTabla() {

    columnaFecha.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            datos.getValue()
                .getFechaHora()
                .format(FORMATO_FECHA)
        )
    );

    columnaTipo.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            datos.getValue().getTipo().name()
        )
    );

    columnaCantidad.setCellValueFactory(datos ->
        new ReadOnlyIntegerWrapper(
            datos.getValue().getCantidad()
        )
    );

    columnaStockResultante.setCellValueFactory(datos ->
        new ReadOnlyIntegerWrapper(
            datos.getValue().getStockResultante()
        )
    );

    columnaTicket.setCellValueFactory(datos -> {
      String referencia = datos.getValue().getReferenciaTicket();

      return new ReadOnlyStringWrapper(
          referencia == null ? "-" : referencia
      );
    });
  }

  private void configurarPaginacion() {

    paginacionMovimientos.setPageFactory(numeroPagina -> {
      mostrarPagina(numeroPagina);
      return new Region();
    });

    actualizarPaginacion();
  }


  private void actualizarPaginacion() {

    int numeroPaginas = (int) Math.ceil(
        (double) movimientosActuales.size()
            / MOVIMIENTOS_POR_PAGINA
    );

    paginacionMovimientos.setPageCount(
        Math.max(1, numeroPaginas)
    );

    paginacionMovimientos.setCurrentPageIndex(0);

    // Cargar explícitamente los movimientos de la primera página.
    mostrarPagina(0);
  }


  private void mostrarPagina(int numeroPagina) {

    int inicio = numeroPagina * MOVIMIENTOS_POR_PAGINA;

    int fin = Math.min(
        inicio + MOVIMIENTOS_POR_PAGINA,
        movimientosActuales.size()
    );

    tablaMovimientos.getItems().setAll(
        movimientosActuales.subList(inicio, fin)
    );
  }

  @FXML
  private void consultarMovimientos() {

    if (servicioInventario == null) {
      etiquetaMensaje.setText(
          "El servicio de inventario no está disponible."
      );
      return;
    }

    try {
      String sku = campoSku.getText();

      movimientosActuales =
          servicioInventario.listarMovimientosPorSku(sku);

      actualizarPaginacion();

      if (movimientosActuales.isEmpty()) {
        etiquetaMensaje.setText(
            "No se encontraron movimientos para ese SKU."
        );
      } else {
        etiquetaMensaje.setText(
            "Se han encontrado "
                + movimientosActuales.size()
                + " movimientos."
        );
      }

    } catch (IllegalArgumentException e) {
      movimientosActuales = List.of();
      actualizarPaginacion();

      etiquetaMensaje.setText(e.getMessage());
    }
  }
}
