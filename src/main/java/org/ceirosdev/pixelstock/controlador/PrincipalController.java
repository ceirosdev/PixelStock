
package org.ceirosdev.pixelstock.controlador;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

import org.ceirosdev.pixelstock.modelo.Tienda;
import org.ceirosdev.pixelstock.servicio.ServicioInventario;
import org.ceirosdev.pixelstock.controlador.DevolucionesController;
import org.ceirosdev.pixelstock.controlador.InventarioController;
import org.ceirosdev.pixelstock.controlador.ProductosController;
import org.ceirosdev.pixelstock.controlador.VentasController;
import org.ceirosdev.pixelstock.servicio.ServicioVentas;

public class PrincipalController {

  @FXML
  private StackPane contenedorPrincipal;

  @FXML
  private VBox sidebar;

  private Button botonActivo;

  private Tienda tienda;

  @FXML
  public void initialize() {

    // Conectar los botones del menú lateral
    configurarBoton("btnInicio", this::mostrarInicio);
    configurarBoton("btnInventario", this::mostrarInventario);
    configurarBoton("btnProductos", this::mostrarProductos);
    configurarBoton("btnVentas", this::mostrarVentas);
    configurarBoton("btnDevoluciones", this::mostrarDevoluciones);
    configurarBoton("btnMovimientos", this::mostrarMovimientos);
  }

  private void configurarBoton(String identificador, Runnable accion) {

    for (var nodo : sidebar.getChildren()) {

      if (nodo instanceof Button boton
          && identificador.equals(boton.getId())) {

        boton.setOnAction(event -> {
          accion.run();
          actualizarBotonActivo(boton);
        });

        return;
      }
    }

    System.err.println("No se encontró el botón: " + identificador);
  }

  private void actualizarBotonActivo(Button nuevoBoton) {

    // Quitar el estilo activo del botón anterior
    if (botonActivo != null) {
      botonActivo.getStyleClass().remove("nav-button-active");

      if (!botonActivo.getStyleClass().contains("nav-button")) {
        botonActivo.getStyleClass().add("nav-button");
      }
    }

    // Aplicar el estilo activo al nuevo botón
    nuevoBoton.getStyleClass().remove("nav-button");

    if (!nuevoBoton.getStyleClass().contains("nav-button-active")) {
      nuevoBoton.getStyleClass().add("nav-button-active");
    }

    botonActivo = nuevoBoton;
  }

  private Button buscarBoton(String identificador) {

    for (var nodo : sidebar.getChildren()) {
      if (nodo instanceof Button boton
          && identificador.equals(boton.getId())) {
        return boton;
      }
    }

    return null;
  }

  private void cargarVista(String nombreVista) {

    try {

      FXMLLoader loader = new FXMLLoader(
          getClass().getResource(
              "/org/ceirosdev/pixelstock/vista/paginas/"
                  + nombreVista
          )
      );

      Parent vista = loader.load();

      // Conectar el servicio cuando abrimos Inventario.
      switch (nombreVista) {
        case "inventario-view.fxml" -> {

          InventarioController controlador = loader.getController();
          controlador.setServicioInventario(new ServicioInventario(tienda));

        }
        case "productos-view.fxml" -> {

          ProductosController controlador = loader.getController();
          controlador.setServicioInventario(new ServicioInventario(tienda));

        }
        case "ventas-view.fxml" -> {

          VentasController controlador = loader.getController();
          controlador.setServicioVentas(new ServicioVentas(tienda));

        }
        case "devoluciones-view.fxml" -> {

          DevolucionesController controlador = loader.getController();
          controlador.setServicioVentas(new ServicioVentas(tienda));
        }
        case "movimientos-view.fxml" -> {
          MovimientosController controlador = loader.getController();
          controlador.setServicioInventario(
              new ServicioInventario(tienda)
          );
        }
        case "inicio-view.fxml" -> {
          InicioController controlador = loader.getController();

          controlador.setServicios(
              new ServicioInventario(tienda),
              new ServicioVentas(tienda)
          );
        }
        default -> {
          // Esta vista no necesita conectar ningún servicio.
        }
      }

      contenedorPrincipal.getChildren().setAll(vista);

    } catch (IOException | RuntimeException e) {

      e.printStackTrace();

      System.err.println(
          "No se pudo cargar la vista: " + nombreVista
      );
    }
  }

  public void setTienda(Tienda tienda) {
    if (tienda == null) {
      throw new IllegalArgumentException(
          "La tienda no puede ser nula."
      );
    }

    this.tienda = tienda;
  }

  public void iniciar() {
    mostrarInicio();
    actualizarBotonActivo(buscarBoton("btnInicio"));
  }

  private void mostrarInicio() {
    cargarVista("inicio-view.fxml");
  }

  private void mostrarInventario() {
    cargarVista("inventario-view.fxml");
  }

  private void mostrarProductos() {
    cargarVista("productos-view.fxml");
  }

  private void mostrarVentas() {
    cargarVista("ventas-view.fxml");
  }

  private void mostrarDevoluciones() {
    cargarVista("devoluciones-view.fxml");
  }

  private void mostrarMovimientos() {
    cargarVista("movimientos-view.fxml");
  }
}
