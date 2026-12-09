package ar.edu.utn.grupo27.evaluaciones.entidades;

public record ArchivoExcel(String nombre,byte[] contenido) {
    public ArchivoExcel { contenido=contenido.clone(); }
    @Override public byte[] contenido(){return contenido.clone();}
}
