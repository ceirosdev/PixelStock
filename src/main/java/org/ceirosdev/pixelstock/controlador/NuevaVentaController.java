
package org.ceirosdev.pixelstock.controlador;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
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

public class NuevaVentaController {

  private static final int LINEAS_POR_PAGINA = 5;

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
  private Pagination paginacionBorrador;

  @FXML
  private Label etiquetaTotal;

  @FXML
  private Label etiquetaMensajeVenta;

  private ServicioVentas servicioVentas;

  private final ObservableList<LineaVenta> lineasBorrador =
      FXCollections.observableArrayList();

  private final NumberFormat formatoEuro =
      NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));

  @FXML
  private void initialize() {
    configurarTabla();
    configurarPaginacion();
    configurarSelectorProductos();
    actualizarTotal();
  }

  public void setServicioVentas(ServicioVentas servicioVentas) {
    if (servicioVentas == null) {
      throw new IllegalArgumentException(
          "El servicio de ventas no puede ser null."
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

        return producto.getSku()
            + " - "
            + producto.getNombre()
            + " (Stock: "
            + producto.getStock()
            + ")";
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
            formatoEuro.format(
                datos.getValue().getPrecioUnitario()
            )
        )
    );

    columnaSubtotal.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            formatoEuro.format(datos.getValue().getSubtotal())
        )
    );
  }

  private void configurarPaginacion() {
    paginacionBorrador.setPageFactory(numeroPagina -> {
      mostrarPaginaBorrador(numeroPagina);
      return new Region();
    });

    lineasBorrador.addListener(
        (javafx.collections.ListChangeListener<LineaVenta>) cambio ->
            actualizarPaginacionBorrador()
    );

    actualizarPaginacionBorrador();
  }

  private void actualizarPaginacionBorrador() {
    int numeroPaginas = Math.max(
        1,
        (int) Math.ceil(
            (double) lineasBorrador.size() / LINEAS_POR_PAGINA
        )
    );

    int paginaActual = Math.min(
        paginacionBorrador.getCurrentPageIndex(),
        numeroPaginas - 1
    );

    paginacionBorrador.setPageCount(numeroPaginas);
    paginacionBorrador.setCurrentPageIndex(paginaActual);

    mostrarPaginaBorrador(paginaActual);
  }

  private void mostrarPaginaBorrador(int numeroPagina) {
    int inicio = numeroPagina * LINEAS_POR_PAGINA;
    int fin = Math.min(
        inicio + LINEAS_POR_PAGINA,
        lineasBorrador.size()
    );

    if (inicio >= lineasBorrador.size()) {
      tablaBorrador.getItems().clear();
      return;
    }

    tablaBorrador.getItems().setAll(
        lineasBorrador.subList(inicio, fin)
    );
  }

  @FXML
  private void agregarProducto() {
    if (servicioVentas == null) {
      etiquetaMensajeVenta.setText(
          "El servicio de ventas no está disponible."
      );
      return;
    }

    Producto producto = comboProducto.getValue();

    if (producto == null) {
      etiquetaMensajeVenta.setText(
          "Selecciona un producto."
      );
      return;
    }

    try {
      int unidades = Integer.parseInt(campoUnidades.getText().trim());

      if (unidades <= 0) {
        throw new IllegalArgumentException(
            "Las unidades deben ser mayores que cero."
        );
      }

      LineaVenta existente = lineasBorrador.stream()
          .filter(linea ->
              linea.getSku().equalsIgnoreCase(producto.getSku())
          )
          .findFirst()
          .orElse(null);

      if (existente != null) {
        int nuevasUnidades = Math.addExact(
            existente.getUnidades(),
            unidades
        );

        LineaVenta actualizada = new LineaVenta(
            existente.getSku(),
            existente.getNombre(),
            nuevasUnidades,
            existente.getPrecioUnitario()
        );

        int indice = lineasBorrador.indexOf(existente);
        lineasBorrador.set(indice, actualizada);

      } else {
        lineasBorrador.add(
            new LineaVenta(
                producto.getSku(),
                producto.getNombre(),
                unidades,
                producto.getPrecio()
            )
        );
      }

      campoUnidades.clear();
      comboProducto.getSelectionModel().clearSelection();

      etiquetaMensajeVenta.setText(
          "Producto añadido al borrador."
      );

      actualizarTotal();

    } catch (NumberFormatException e) {
      etiquetaMensajeVenta.setText(
          "Introduce un número válido de unidades."
      );

    } catch (ArithmeticException e) {
      etiquetaMensajeVenta.setText(
          "La cantidad total supera el límite permitido."
      );

    } catch (IllegalArgumentException e) {
      etiquetaMensajeVenta.setText(e.getMessage());
    }
  }

  @FXML
  private void confirmarVenta() {
    if (servicioVentas == null) {
      etiquetaMensajeVenta.setText(
          "El servicio de ventas no está disponible."
      );
      return;
    }

    if (lineasBorrador.isEmpty()) {
      etiquetaMensajeVenta.setText(
          "Añade al menos un producto antes de confirmar."
      );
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

      etiquetaMensajeVenta.setText(
          "Venta registrada correctamente. Ticket: "
              + ticket.getNumero()
      );

      comboProducto.setItems(
          FXCollections.observableArrayList(
              servicioVentas.listarProductos()
          )
      );

    } catch (IllegalArgumentException | IllegalStateException e) {
      etiquetaMensajeVenta.setText(e.getMessage());
    }
  }

  @FXML
  private void cancelarVenta() {
    lineasBorrador.clear();
    campoUnidades.clear();
    comboProducto.getSelectionModel().clearSelection();

    actualizarTotal();

    etiquetaMensajeVenta.setText(
        "Borrador de venta cancelado."
    );
  }

  private void actualizarTotal() {
    BigDecimal total = lineasBorrador.stream()
        .map(LineaVenta::getSubtotal)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    etiquetaTotal.setText(formatoEuro.format(total));
  }
}
