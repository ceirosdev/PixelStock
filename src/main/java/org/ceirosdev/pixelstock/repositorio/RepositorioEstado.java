
package org.ceirosdev.pixelstock.repositorio;

import org.ceirosdev.pixelstock.modelo.Tienda;

import java.io.IOException;

public interface RepositorioEstado {

  void guardar(Tienda tienda) throws IOException;

  Tienda cargar() throws IOException;

  boolean existeArchivo();
}
