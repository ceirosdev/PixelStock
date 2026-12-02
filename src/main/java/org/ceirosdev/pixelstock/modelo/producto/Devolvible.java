package org.ceirosdev.pixelstock.modelo.producto;

/**
 * Define el comportamiento de los productos que admiten devolución.
 */
public interface Devolvible {

  boolean aceptaDevolucion(boolean precintado, boolean sinUso);
}