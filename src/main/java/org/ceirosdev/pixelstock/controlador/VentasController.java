package org.ceirosdev.pixelstock.controlador;

import javafx.fxml.FXML;
import org.ceirosdev.pixelstock.servicio.ServicioVentas;

public class VentasController {

  @FXML
  private NuevaVentaController nuevaVentaController;

  @FXML
  private ConsultarTicketsController consultarTicketsController;

  public void setServicioVentas(ServicioVentas servicioVentas) {

    if (servicioVentas == null) {
      throw new IllegalArgumentException(
          "El servicio de ventas no puede ser null."
      );
    }

    if (nuevaVentaController == null) {
      throw new IllegalStateException(
          "No se ha podido cargar el controlador de nueva venta."
      );
    }

    if (consultarTicketsController == null) {
      throw new IllegalStateException(
          "No se ha podido cargar el controlador de consulta de tickets."
      );
    }

    nuevaVentaController.setServicioVentas(servicioVentas);
    consultarTicketsController.setServicioVentas(servicioVentas);
  }
}
