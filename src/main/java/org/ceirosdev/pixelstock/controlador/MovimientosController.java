
package org.ceirosdev.pixelstock.controlador;

import javafx.collections.FXCollections;
import javafx.scene.control.Label;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import org.ceirosdev.pixelstock.modelo.movimiento.Movimiento;
import org.ceirosdev.pixelstock.servicio.ServicioInventario;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class MovimientosController {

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

  private ServicioInventario servicioInventario;

  private static final DateTimeFormatter FORMATO_FECHA =
      DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

  @FXML
  private void initialize() {
    configurarTabla();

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

      List<Movimiento> movimientos =
          servicioInventario.listarMovimientosPorSku(sku);

      tablaMovimientos.setItems(
          FXCollections.observableArrayList(movimientos)
      );

      if (movimientos.isEmpty()) {
        etiquetaMensaje.setText(
            "No se encontraron movimientos para ese SKU."
        );
      } else {
        etiquetaMensaje.setText(
            "Se han encontrado "
                + movimientos.size()
                + " movimientos."
        );
      }

    } catch (IllegalArgumentException e) {
      etiquetaMensaje.setText(e.getMessage());
      tablaMovimientos.getItems().clear();
    }
  }
}
