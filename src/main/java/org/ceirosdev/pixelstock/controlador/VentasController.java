package org.ceirosdev.pixelstock.controlador;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.util.StringConverter;

import org.ceirosdev.pixelstock.modelo.producto.Producto;
import org.ceirosdev.pixelstock.modelo.venta.LineaVenta;
import org.ceirosdev.pixelstock.modelo.venta.Ticket;
import org.ceirosdev.pixelstock.servicio.ServicioVentas;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VentasController {

  @FXML
  private ComboBox<Producto> comboProducto;

  @FXML
  private TextField campoUnidades;

  @FXML
  private TableView<LineaVenta> tablaBorrador;

  @FXML
  private TableColumn<LineaVenta, String> columnaSku;

  @FXML
  private TableColumn<LineaVenta, String> columnaNombre;

  @FXML
  private TableColumn<LineaVenta, String> columnaUnidades;

  @FXML
  private TableColumn<LineaVenta, String> columnaPrecio;

  @FXML
  private TableColumn<LineaVenta, String> columnaSubtotal;

  @FXML
  private Label etiquetaTotal;

  @FXML
  private Label etiquetaMensaje;

  @FXML
  private TextField campoNumeroTicket;

  @FXML
  private TableView<LineaVenta> tablaLineasTicket;

  @FXML
  private TableColumn<LineaVenta, String> columnaTicketSku;

  @FXML
  private TableColumn<LineaVenta, String> columnaTicketNombre;

  @FXML
  private TableColumn<LineaVenta, String> columnaTicketUnidades;

  @FXML
  private TableColumn<LineaVenta, String> columnaTicketDevueltas;

  @FXML
  private TableColumn<LineaVenta, String> columnaTicketPrecio;

  @FXML
  private TableColumn<LineaVenta, String> columnaTicketSubtotal;

  @FXML
  private Label etiquetaNumeroTicket;

  @FXML
  private Label etiquetaTotalOriginal;

  @FXML
  private Label etiquetaTotalReembolsado;

  @FXML
  private Label etiquetaTotalNeto;

  private ServicioVentas servicioVentas;

  private final ObservableList<LineaVenta> lineasBorrador =
      FXCollections.observableArrayList();

  private final NumberFormat formatoEuro =
      NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));

  @FXML
  private void initialize() {
    configurarTabla();
    tablaBorrador.setItems(lineasBorrador);
    configurarSelectorProductos();
    configurarTablaTicket();
    actualizarTotal();
  }

  public void setServicioVentas(ServicioVentas servicioVentas) {
    if (servicioVentas == null) {
      throw new IllegalArgumentException(
          "El servicio de ventas no puede ser nulo."
      );
    }

    this.servicioVentas = servicioVentas;

    comboProducto.setItems(
        FXCollections.observableArrayList(
            servicioVentas.listarProductos()
        )
    );
  }

  private void configurarSelectorProductos() {
    comboProducto.setConverter(new StringConverter<>() {
      @Override
      public String toString(Producto producto) {
        if (producto == null) {
          return "";
        }

        return producto.getSku() + " - " + producto.getNombre()
            + " (Stock: " + producto.getStock() + ")";
      }

      @Override
      public Producto fromString(String texto) {
        return null;
      }
    });
  }

  private void configurarTabla() {
    columnaSku.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(datos.getValue().getSku())
    );

    columnaNombre.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(datos.getValue().getNombre())
    );

    columnaUnidades.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            String.valueOf(datos.getValue().getUnidades())
        )
    );

    columnaPrecio.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            formatoEuro.format(datos.getValue().getPrecioUnitario())
        )
    );

    columnaSubtotal.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            formatoEuro.format(datos.getValue().getSubtotal())
        )
    );
  }

  private void configurarTablaTicket() {
    columnaTicketSku.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(datos.getValue().getSku())
    );

    columnaTicketNombre.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(datos.getValue().getNombre())
    );

    columnaTicketUnidades.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            String.valueOf(datos.getValue().getUnidades())
        )
    );

    columnaTicketDevueltas.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            String.valueOf(datos.getValue().getUnidadesDevueltas())
        )
    );

    columnaTicketPrecio.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            formatoEuro.format(datos.getValue().getPrecioUnitario())
        )
    );

    columnaTicketSubtotal.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            formatoEuro.format(datos.getValue().getSubtotal())
        )
    );
  }

  @FXML
  private void agregarProducto() {
    if (servicioVentas == null) {
      etiquetaMensaje.setText("El servicio de ventas no está disponible.");
      return;
    }

    Producto producto = comboProducto.getValue();

    if (producto == null) {
      etiquetaMensaje.setText("Selecciona un producto.");
      return;
    }

    int unidades;

    try {
      unidades = Integer.parseInt(campoUnidades.getText().trim());

      if (unidades <= 0) {
        etiquetaMensaje.setText(
            "Las unidades deben ser mayores que cero."
        );
        return;
      }
    } catch (NumberFormatException e) {
      etiquetaMensaje.setText(
          "Introduce un número entero válido."
      );
      return;
    }

    try {
      boolean encontrado = false;

      for (int i = 0; i < lineasBorrador.size(); i++) {
        LineaVenta linea = lineasBorrador.get(i);

        if (linea.getSku().equals(producto.getSku())) {
          int totalUnidades = Math.addExact(
              linea.getUnidades(),
              unidades
          );

          lineasBorrador.set(i, new LineaVenta(
              producto.getSku(),
              producto.getNombre(),
              totalUnidades,
              producto.getPrecio()
          ));

          encontrado = true;
          break;
        }
      }

      if (!encontrado) {
        lineasBorrador.add(new LineaVenta(
            producto.getSku(),
            producto.getNombre(),
            unidades,
            producto.getPrecio()
        ));
      }

      campoUnidades.clear();
      comboProducto.getSelectionModel().clearSelection();
      etiquetaMensaje.setText("Producto añadido al borrador.");
      actualizarTotal();

    } catch (ArithmeticException e) {
      etiquetaMensaje.setText(
          "La cantidad total es demasiado grande."
      );
    } catch (IllegalArgumentException e) {
      etiquetaMensaje.setText(e.getMessage());
    }
  }

  @FXML
  private void confirmarVenta() {
    if (servicioVentas == null) {
      etiquetaMensaje.setText("El servicio de ventas no está disponible.");
      return;
    }

    if (lineasBorrador.isEmpty()) {
      etiquetaMensaje.setText("No hay líneas de venta.");
      return;
    }

    try {
      Ticket ticket = servicioVentas.registrarVenta(
          new ArrayList<>(lineasBorrador)
      );

      lineasBorrador.clear();
      campoUnidades.clear();
      comboProducto.getSelectionModel().clearSelection();
      actualizarTotal();

      etiquetaMensaje.setText(
          "Venta registrada. Ticket " + ticket.getNumero()
      );

      comboProducto.setItems(
          FXCollections.observableArrayList(
              servicioVentas.listarProductos()
          )
      );

    } catch (IllegalArgumentException | IllegalStateException e) {
      etiquetaMensaje.setText(e.getMessage());
    }
  }

  @FXML
  private void cancelarVenta() {
    lineasBorrador.clear();
    campoUnidades.clear();
    comboProducto.getSelectionModel().clearSelection();
    actualizarTotal();

    etiquetaMensaje.setText("Borrador de venta cancelado.");
  }

  private void actualizarTotal() {
    BigDecimal total = BigDecimal.ZERO;

    for (LineaVenta linea : lineasBorrador) {
      total = total.add(linea.getSubtotal());
    }

    etiquetaTotal.setText(formatoEuro.format(total));
  }

  @FXML
  private void consultarTicket() {
    if (servicioVentas == null) {
      etiquetaMensaje.setText(
          "El servicio de ventas no está disponible."
      );
      return;
    }

    try {
      String numero = campoNumeroTicket.getText();

      Ticket ticket = servicioVentas.buscarTicket(numero);

      tablaLineasTicket.setItems(
          FXCollections.observableArrayList(ticket.getLineas())
      );

      etiquetaNumeroTicket.setText(
          "Ticket: " + ticket.getNumero()
      );

      etiquetaTotalOriginal.setText(
          formatoEuro.format(ticket.getTotalOriginal())
      );

      etiquetaTotalReembolsado.setText(
          formatoEuro.format(ticket.getTotalReembolsado())
      );

      etiquetaTotalNeto.setText(
          formatoEuro.format(ticket.getTotalNeto())
      );

      etiquetaMensaje.setText("Ticket consultado correctamente.");

    } catch (IllegalArgumentException e) {
      tablaLineasTicket.getItems().clear();

      etiquetaNumeroTicket.setText("Ticket: —");
      etiquetaTotalOriginal.setText("—");
      etiquetaTotalReembolsado.setText("—");
      etiquetaTotalNeto.setText("—");

      etiquetaMensaje.setText(e.getMessage());
    }
  }
}