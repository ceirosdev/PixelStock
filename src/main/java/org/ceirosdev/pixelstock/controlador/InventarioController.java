package org.ceirosdev.pixelstock.controlador;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;

import org.ceirosdev.pixelstock.modelo.producto.Accesorio;
import org.ceirosdev.pixelstock.modelo.producto.CodigoDigital;
import org.ceirosdev.pixelstock.modelo.producto.Producto;
import org.ceirosdev.pixelstock.modelo.producto.VideojuegoFisico;
import org.ceirosdev.pixelstock.servicio.ServicioInventario;

import java.util.ArrayList;
import java.util.List;

public class InventarioController {

  private static final int PRODUCTOS_POR_PAGINA = 5;

  @FXML
  private TableView<Producto> tablaInventario;

  @FXML
  private TableColumn<Producto, String> columnaSku;

  @FXML
  private TableColumn<Producto, String> columnaNombre;

  @FXML
  private TableColumn<Producto, String> columnaTipo;

  @FXML
  private TableColumn<Producto, String> columnaPrecio;

  @FXML
  private TableColumn<Producto, String> columnaStock;

  @FXML
  private TableColumn<Producto, String> columnaUmbral;

  @FXML
  private Pagination paginacionInventario;

  @FXML
  private TextField campoUnidadesReposicion;

  @FXML
  private Label etiquetaMensajeReposicion;

  @FXML
  private Label etiquetaStockBajo;

  private ServicioInventario servicioInventario;

  private List<Producto> productosActuales = new ArrayList<>();

  private boolean mostrandoStockBajo;

  @FXML
  public void initialize() {
    configurarColumnas();

    paginacionInventario.setPageFactory(numeroPagina -> {
      mostrarPagina(numeroPagina);

      Region paginaVacia = new Region();
      paginaVacia.setMinHeight(0);
      paginaVacia.setPrefHeight(0);
      paginaVacia.setMaxHeight(0);

      return paginaVacia;
    });
  }

  public void setServicioInventario(
      ServicioInventario servicioInventario) {

    if (servicioInventario == null) {
      throw new IllegalArgumentException(
          "El servicio de inventario no puede ser nulo."
      );
    }

    this.servicioInventario = servicioInventario;
    mostrandoStockBajo = false;
    actualizarTabla();
  }

  private void configurarColumnas() {

    columnaSku.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            datos.getValue().getSku()
        )
    );

    columnaNombre.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            datos.getValue().getNombre()
        )
    );

    columnaTipo.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            obtenerTipo(datos.getValue())
        )
    );

    columnaPrecio.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            datos.getValue().getPrecio().toPlainString() + " €"
        )
    );

    columnaStock.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            String.valueOf(datos.getValue().getStock())
        )
    );

    columnaUmbral.setCellValueFactory(datos ->
        new ReadOnlyStringWrapper(
            String.valueOf(datos.getValue().getUmbral())
        )
    );
  }

  private String obtenerTipo(Producto producto) {

    if (producto instanceof VideojuegoFisico) {
      return "Físico";
    }

    if (producto instanceof Accesorio) {
      return "Accesorio";
    }

    if (producto instanceof CodigoDigital) {
      return "Digital";
    }

    return "Desconocido";
  }

  @FXML
  private void reponerStock() {

    if (servicioInventario == null) {
      etiquetaMensajeReposicion.setText(
          "El inventario todavía no está disponible."
      );
      return;
    }

    Producto productoSeleccionado =
        tablaInventario.getSelectionModel().getSelectedItem();

    if (productoSeleccionado == null) {
      etiquetaMensajeReposicion.setText(
          "Selecciona un producto de la tabla."
      );
      return;
    }

    try {
      int unidades = Integer.parseInt(
          campoUnidadesReposicion.getText().trim()
      );

      if (unidades <= 0) {
        throw new IllegalArgumentException(
            "Introduce un número entero mayor que cero."
        );
      }

      servicioInventario.reponerStock(
          productoSeleccionado.getSku(),
          unidades
      );

      actualizarDatosTabla();

      campoUnidadesReposicion.clear();

      etiquetaMensajeReposicion.setText(
          "Reposición registrada. Nuevo stock: "
              + productoSeleccionado.getStock()
              + " ud."
      );

    } catch (NumberFormatException e) {
      etiquetaMensajeReposicion.setText(
          "Introduce un número entero válido."
      );

    } catch (IllegalArgumentException | ArithmeticException e) {
      etiquetaMensajeReposicion.setText(e.getMessage());
    }
  }

  public void actualizarTabla() {

    if (servicioInventario == null) {
      return;
    }

    productosActuales = new ArrayList<>(
        servicioInventario.listarProductos()
    );

    actualizarPaginacion();

    int cantidadStockBajo =
        servicioInventario.listarStockBajo().size();

    etiquetaStockBajo.setText(
        "Productos con stock bajo: " + cantidadStockBajo
    );
  }

  private void actualizarDatosTabla() {

    if (mostrandoStockBajo) {
      productosActuales = new ArrayList<>(
          servicioInventario.listarStockBajo()
      );
    } else {
      productosActuales = new ArrayList<>(
          servicioInventario.listarProductos()
      );
    }

    int cantidadStockBajo =
        servicioInventario.listarStockBajo().size();

    etiquetaStockBajo.setText(
        "Productos con stock bajo: " + cantidadStockBajo
    );

    actualizarPaginacion();
  }

  private void actualizarPaginacion() {

    int numeroPaginas = Math.max(
        1,
        (int) Math.ceil(
            (double) productosActuales.size()
                / PRODUCTOS_POR_PAGINA
        )
    );

    paginacionInventario.setPageCount(numeroPaginas);
    paginacionInventario.setCurrentPageIndex(0);

    mostrarPagina(0);
  }

  private void mostrarPagina(int numeroPagina) {

    int inicio = numeroPagina * PRODUCTOS_POR_PAGINA;

    if (inicio >= productosActuales.size()) {
      tablaInventario.getItems().clear();
      return;
    }

    int fin = Math.min(
        inicio + PRODUCTOS_POR_PAGINA,
        productosActuales.size()
    );

    tablaInventario.getItems().setAll(
        productosActuales.subList(inicio, fin)
    );
  }

  @FXML
  private void mostrarStockBajo() {

    if (servicioInventario == null) {
      return;
    }

    mostrandoStockBajo = true;

    productosActuales = new ArrayList<>(
        servicioInventario.listarStockBajo()
    );

    actualizarPaginacion();

    if (productosActuales.isEmpty()) {
      etiquetaMensajeReposicion.setText(
          "No hay productos con stock bajo."
      );
    } else {
      etiquetaMensajeReposicion.setText(
          "Mostrando productos con stock bajo: "
              + productosActuales.size()
      );
    }
  }

  @FXML
  private void mostrarTodos() {

    mostrandoStockBajo = false;
    actualizarTabla();
    etiquetaMensajeReposicion.setText("");
  }
}
