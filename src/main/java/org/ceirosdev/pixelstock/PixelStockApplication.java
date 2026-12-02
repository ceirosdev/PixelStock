
package org.ceirosdev.pixelstock;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.scene.Parent;

import org.ceirosdev.pixelstock.controlador.PrincipalController;
import org.ceirosdev.pixelstock.modelo.Tienda;
import org.ceirosdev.pixelstock.repositorio.RepositorioFichero;

import java.io.IOException;

public class PixelStockApplication extends Application {

  private Tienda tienda;
  private RepositorioFichero repositorio;

  @Override
  public void start(Stage stage) throws IOException {

    repositorio = new RepositorioFichero();

    // Recuperamos los datos guardados o creamos una tienda vacía.
    try {
      tienda = repositorio.cargar();

      if (tienda == null) {
        tienda = new Tienda();
        System.out.println(
            "No hay datos guardados. Inventario vacío."
        );
      } else {
        System.out.println("Datos recuperados.");
      }

    } catch (IOException e) {
      mostrarError(
          "Error al cargar los datos. "
              + "No se ha modificado el fichero."
      );

      Platform.exit();
      return;
    }

    // Cargamos la ventana principal.
    FXMLLoader fxmlLoader = new FXMLLoader(
        PixelStockApplication.class.getResource(
            "vista/principal-view.fxml"
        )
    );

    Parent root = fxmlLoader.load();

    // Obtenemos el controlador principal.
    PrincipalController controlador = fxmlLoader.getController();

    // Compartimos la tienda recuperada con el controlador.
    controlador.setTienda(tienda);

    // Ahora podemos mostrar la página inicial.
    controlador.iniciar();

    Scene scene = new Scene(root, 1000, 650);

    stage.setTitle("PixelStock - Gestión de inventario");
    stage.setScene(scene);
    stage.setMinWidth(800);
    stage.setMinHeight(350);

    // Guardamos los datos antes de cerrar la aplicación.
    stage.setOnCloseRequest(event -> {
      try {
        repositorio.guardar(tienda);
        System.out.println("Datos guardados.");

      } catch (IOException e) {
        event.consume();

        mostrarError(
            "No se pudieron guardar los datos. "
                + "La aplicación seguirá abierta."
        );
      }
    });

    stage.show();
  }

  private void mostrarError(String mensaje) {
    Alert alerta = new Alert(Alert.AlertType.ERROR);
    alerta.setTitle("PixelStock");
    alerta.setHeaderText("Error de persistencia");
    alerta.setContentText(mensaje);
    alerta.showAndWait();
  }

  public Tienda getTienda() {
    return tienda;
  }
}
