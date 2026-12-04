package org.ceirosdev.pixelstock.controlador;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import org.ceirosdev.pixelstock.modelo.movimiento.Movimiento;
import org.ceirosdev.pixelstock.modelo.movimiento.TipoMovimiento;
import org.ceirosdev.pixelstock.servicio.ServicioInventario;
import org.ceirosdev.pixelstock.servicio.ServicioVentas;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class InicioController {

  @FXML
  private Label etiquetaNumeroProductos;

  @FXML
  private Label etiquetaStockBajo;

  @FXML
  private Label etiquetaNumeroVentas;

  @FXML
  private VBox listaActividadReciente;

  private ServicioInventario servicioInventario;
  private ServicioVentas servicioVentas;

  private static final DateTimeFormatter FORMATO_FECHA =
      DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

  public void setServicios(
      ServicioInventario servicioInventario,
      ServicioVentas servicioVentas
  ) {
    this.servicioInventario = Objects.requireNonNull(servicioInventario);
    this.servicioVentas = Objects.requireNonNull(servicioVentas);

    actualizarDatos();
  }

  private void actualizarDatos() {

    etiquetaNumeroProductos.setText(
        String.valueOf(servicioInventario.listarProductos().size())
    );

    etiquetaStockBajo.setText(
        String.valueOf(servicioInventario.listarStockBajo().size())
    );

    etiquetaNumeroVentas.setText(
        String.valueOf(servicioVentas.listarTickets().size())
    );

    actualizarActividadReciente();
  }

  private void actualizarActividadReciente() {

    listaActividadReciente.getChildren().clear();

    List<Movimiento> movimientos = servicioInventario.listarMovimientos()
        .stream()
        .sorted(Comparator.comparing(
            Movimiento::getFechaHora
        ).reversed())
        .limit(5)
        .toList();

    if (movimientos.isEmpty()) {
      Label mensaje = new Label(
          "Todavía no hay movimientos registrados."
      );
      mensaje.getStyleClass().add("stat-description");
      mensaje.setWrapText(true);

      listaActividadReciente.getChildren().add(mensaje);
      return;
    }

    for (Movimiento movimiento : movimientos) {
      listaActividadReciente.getChildren().add(
          crearFilaActividad(movimiento)
      );
    }
  }

  private HBox crearFilaActividad(Movimiento movimiento) {

    HBox fila = new HBox(12);
    fila.setAlignment(Pos.CENTER_LEFT);
    fila.setPadding(new Insets(10));
    fila.setStyle(
        "-fx-background-color: #F5F7FA;" +
            "-fx-background-radius: 8;"
    );

    // Fecha y hora
    Label fecha = new Label(
        movimiento.getFechaHora().format(FORMATO_FECHA)
    );
    fecha.setMinWidth(125);
    fecha.setStyle(
        "-fx-font-size: 11px;" +
            "-fx-text-fill: #64748B;"
    );

    // Tipo de movimiento
    Label tipo = new Label(obtenerNombreTipo(movimiento.getTipo()));
    tipo.setMinWidth(100);
    tipo.setAlignment(Pos.CENTER);
    tipo.setPadding(new Insets(5, 8, 5, 8));
    tipo.setStyle(obtenerEstiloTipo(movimiento.getTipo()));

    // Información del producto
    VBox detalles = new VBox(4);

    Label producto = new Label(
        movimiento.getSku() + " · " +
            movimiento.getCantidad() + " ud."
    );
    producto.setStyle(
        "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #1E293B;"
    );

    String textoSecundario =
        "Stock resultante: " + movimiento.getStockResultante();

    if (movimiento.getReferenciaTicket() != null) {
      textoSecundario +=
          " · Ticket: " + movimiento.getReferenciaTicket();
    }

    Label informacion = new Label(textoSecundario);
    informacion.setWrapText(true);
    informacion.setStyle(
        "-fx-font-size: 11px;" +
            "-fx-text-fill: #64748B;"
    );

    detalles.getChildren().addAll(producto, informacion);
    HBox.setHgrow(detalles, Priority.ALWAYS);

    fila.getChildren().addAll(fecha, tipo, detalles);

    return fila;
  }

  private String obtenerNombreTipo(TipoMovimiento tipo) {

    return switch (tipo) {
      case ENTRADA -> "ENTRADA";
      case SALIDA -> "SALIDA";
      case DEVOLUCION -> "DEVOLUCIÓN";
    };
  }

  private String obtenerEstiloTipo(TipoMovimiento tipo) {

    return switch (tipo) {
      case ENTRADA ->
          "-fx-background-color: #DCFCE7;" +
              "-fx-text-fill: #166534;" +
              "-fx-background-radius: 6;" +
              "-fx-font-size: 10px;" +
              "-fx-font-weight: bold;";

      case SALIDA ->
          "-fx-background-color: #FEE2E2;" +
              "-fx-text-fill: #991B1B;" +
              "-fx-background-radius: 6;" +
              "-fx-font-size: 10px;" +
              "-fx-font-weight: bold;";

      case DEVOLUCION ->
          "-fx-background-color: #DBEAFE;" +
              "-fx-text-fill: #1E40AF;" +
              "-fx-background-radius: 6;" +
              "-fx-font-size: 10px;" +
              "-fx-font-weight: bold;";
    };
  }
}
