
package org.ceirosdev.pixelstock.controlador;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import org.ceirosdev.pixelstock.modelo.producto.Accesorio;
import org.ceirosdev.pixelstock.modelo.producto.CodigoDigital;
import org.ceirosdev.pixelstock.modelo.producto.Producto;
import org.ceirosdev.pixelstock.modelo.producto.VideojuegoFisico;
import org.ceirosdev.pixelstock.servicio.ServicioInventario;

import java.math.BigDecimal;

public class ProductosController {

  @FXML
  private ComboBox<String> comboTipoProducto;

  @FXML
  private TextField campoSku;

  @FXML
  private TextField campoNombre;

  @FXML
  private Label etiquetaDatoEspecifico;

  @FXML
  private TextField campoDatoEspecifico;

  @FXML
  private TextField campoPrecio;

  @FXML
  private TextField campoUmbral;

  @FXML
  private Label etiquetaMensaje;

  private ServicioInventario servicioInventario;

  @FXML
  public void initialize() {
    comboTipoProducto.setItems(
        FXCollections.observableArrayList(
            "Videojuego físico",
            "Accesorio",
            "Código digital"
        )
    );

    comboTipoProducto.getSelectionModel()
        .selectedItemProperty()
        .addListener((observable, anterior, nuevo) ->
            actualizarDatoEspecifico(nuevo)
        );

    campoDatoEspecifico.setDisable(true);
  }

  public void setServicioInventario(ServicioInventario servicioInventario) {
    if (servicioInventario == null) {
      throw new IllegalArgumentException(
          "El servicio de inventario no puede ser nulo."
      );
    }

    this.servicioInventario = servicioInventario;
  }

  private void actualizarDatoEspecifico(String tipo) {
    if (tipo == null) {
      etiquetaDatoEspecifico.setText("Dato específico:");
      campoDatoEspecifico.setPromptText("");
      campoDatoEspecifico.clear();
      campoDatoEspecifico.setDisable(true);
      return;
    }

    campoDatoEspecifico.setDisable(false);

    switch (tipo) {
      case "Videojuego físico" -> {
        etiquetaDatoEspecifico.setText("Plataforma:");
        campoDatoEspecifico.setPromptText("Ej. Switch");
      }
      case "Accesorio" -> {
        etiquetaDatoEspecifico.setText("Compatibilidad:");
        campoDatoEspecifico.setPromptText("Ej. PC / Switch");
      }
      case "Código digital" -> {
        etiquetaDatoEspecifico.setText("Plataforma de canje:");
        campoDatoEspecifico.setPromptText("Ej. PC");
      }
    }

    campoDatoEspecifico.clear();
  }

  @FXML
  private void registrarProducto() {
    if (servicioInventario == null) {
      etiquetaMensaje.setText(
          "El servicio de productos todavía no está disponible."
      );
      return;
    }

    try {
      String tipo = comboTipoProducto.getValue();

      if (tipo == null) {
        throw new IllegalArgumentException(
            "Selecciona un tipo de producto."
        );
      }

      String sku = campoSku.getText().trim();
      String nombre = campoNombre.getText().trim();
      String datoEspecifico = campoDatoEspecifico.getText().trim();

      BigDecimal precio = new BigDecimal(
          campoPrecio.getText().trim().replace(',', '.')
      );

      int umbral = Integer.parseInt(campoUmbral.getText().trim());

      Producto producto = switch (tipo) {
        case "Videojuego físico" ->
            new VideojuegoFisico(
                sku, nombre, precio, umbral, datoEspecifico
            );

        case "Accesorio" ->
            new Accesorio(
                sku, nombre, precio, umbral, datoEspecifico
            );

        case "Código digital" ->
            new CodigoDigital(
                sku, nombre, precio, umbral, datoEspecifico
            );

        default -> throw new IllegalArgumentException(
            "El tipo de producto seleccionado no es válido."
        );
      };

      servicioInventario.registrarProducto(producto);

      limpiarFormulario();

      etiquetaMensaje.setText(
          "Producto " + producto.getSku()
              + " registrado. Stock inicial: 0."
      );

    } catch (NumberFormatException e) {
      etiquetaMensaje.setText(
          "Revisa el precio y el umbral: introduce valores válidos."
      );

    } catch (IllegalArgumentException e) {
      etiquetaMensaje.setText(e.getMessage());
    }
  }

  private void limpiarFormulario() {
    comboTipoProducto.getSelectionModel().clearSelection();
    campoSku.clear();
    campoNombre.clear();
    campoDatoEspecifico.clear();
    campoPrecio.clear();
    campoUmbral.clear();
    campoDatoEspecifico.setDisable(true);
  }
}
