
package org.ceirosdev.pixelstock.repositorio;

import org.ceirosdev.pixelstock.modelo.Tienda;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class RepositorioFichero implements RepositorioEstado {

  private final Path archivo;

  public RepositorioFichero() {
    this(Path.of("datos", "pixelstock.dat"));
  }

  public RepositorioFichero(Path archivo) {
    if (archivo == null) {
      throw new IllegalArgumentException(
          "La ruta del archivo no puede ser nula."
      );
    }

    this.archivo = archivo.toAbsolutePath().normalize();
  }

  @Override
  public void guardar(Tienda tienda) throws IOException {
    if (tienda == null) {
      throw new IllegalArgumentException(
          "No se puede guardar una tienda nula."
      );
    }

    Path directorio = archivo.getParent();

    Files.createDirectories(directorio);

    // Creamos un temporal en el mismo directorio.
    Path temporal = Files.createTempFile(
        directorio,
        "pixelstock-",
        ".tmp"
    );

    boolean guardadoCorrectamente = false;

    try {
      // Escribimos la tienda completa en el temporal.
      try (ObjectOutputStream salida = new ObjectOutputStream(
          Files.newOutputStream(temporal))) {

        salida.writeObject(tienda);
        salida.flush();
      }

      // Sustituimos el fichero definitivo solo tras escribir correctamente.
      try {
        Files.move(
            temporal,
            archivo,
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE
        );
      } catch (AtomicMoveNotSupportedException e) {
        Files.move(
            temporal,
            archivo,
            StandardCopyOption.REPLACE_EXISTING
        );
      }

      guardadoCorrectamente = true;

    } finally {
      // Si algo falla, eliminamos el temporal.
      if (!guardadoCorrectamente) {
        Files.deleteIfExists(temporal);
      }
    }
  }

  @Override
  public Tienda cargar() throws IOException {
    if (!existeArchivo()) {
      return null;
    }

    try (ObjectInputStream entrada = new ObjectInputStream(
        Files.newInputStream(archivo))) {

      Object objeto = entrada.readObject();

      if (!(objeto instanceof Tienda tienda)) {
        throw new IOException(
            "El archivo no contiene un estado válido de PixelStock."
        );
      }

      return tienda;

    } catch (ClassNotFoundException | ClassCastException e) {
      throw new IOException(
          "No se pudo interpretar el archivo de datos.",
          e
      );
    }
  }

  @Override
  public boolean existeArchivo() {
    return Files.isRegularFile(archivo);
  }
}
