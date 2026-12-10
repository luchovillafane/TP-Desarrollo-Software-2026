package ar.edu.utn.grupo27.evaluaciones.servicios;

/** Adapter: contrato de entrada independiente del transporte HTTP. */
public interface ArchivoImportable {
    String nombre();
    byte[] contenido();
}
