
package org.ceirosdev.pixelstock.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.ceirosdev.pixelstock.servicio.ServicioVentas;

import java.math.BigDecimal;

public class DevolucionesController {

  @FXML
  private TextField campoNumeroTicket;

  @FXML
  private TextField campoSku;

  @FXML
  private TextField campoUnidades;

  @FXML
  private Label etiquetaMensaje;

  @FXML
  private Label etiquetaReembolso;

  @FXML
  private CheckBox casillaPrecintado;

  @FXML
  private CheckBox casillaSinUso;

  private ServicioVentas servicioVentas;

  public void setServicioVentas(ServicioVentas servicioVentas) {
    if (servicioVentas == null) {
      throw new IllegalArgumentException(
          "El servicio de ventas no puede ser nulo."
      );
    }

    this.servicioVentas = servicioVentas;
  }

  @FXML
  private void registrarDevolucion() {

    if (servicioVentas == null) {
      etiquetaMensaje.setText(
          "Error: el servicio de ventas no está disponible."
      );
      return;
    }

    try {
      String numeroTicket = campoNumeroTicket.getText();
      String sku = campoSku.getText();

      int unidades = Integer.parseInt(
          campoUnidades.getText().trim()
      );

      boolean precintado = casillaPrecintado.isSelected();
      boolean sinUso = casillaSinUso.isSelected();

      BigDecimal reembolso = servicioVentas.registrarDevolucion(
          numeroTicket,
          sku,
          unidades,
          precintado,
          sinUso
      );

      etiquetaReembolso.setText(
          reembolso.toPlainString() + " €"
      );

      etiquetaMensaje.setText(
          "Devolución registrada correctamente."
      );

      campoNumeroTicket.clear();
      campoSku.clear();
      campoUnidades.clear();

      casillaPrecintado.setSelected(false);
      casillaSinUso.setSelected(false);

    } catch (NumberFormatException e) {
      etiquetaMensaje.setText(
          "Introduce un número entero válido de unidades."
      );

    } catch (IllegalArgumentException | IllegalStateException e) {
      etiquetaMensaje.setText(e.getMessage());
    }
  }
}
