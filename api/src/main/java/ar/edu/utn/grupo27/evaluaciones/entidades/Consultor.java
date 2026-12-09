package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class Consultor {
    private int idConsultor;
    private final String usuario;
    private final String apellido;
    private final String nombre;
    private final String email;
    private final boolean activo;

    public Consultor(int idConsultor, String usuario, String apellido, String nombre, String email, boolean activo) {
        this.idConsultor = Dominio.id(idConsultor);
        this.usuario = Dominio.texto(usuario, 100, true, "usuario");
        this.apellido = Dominio.texto(apellido, 100, true, "apellido");
        this.nombre = Dominio.texto(nombre, 150, true, "nombre");
        this.email = Dominio.texto(email, 254, false, "email");
        this.activo = activo;
    }

    public void asignarId(int id) { if (idConsultor != 0) throw new IllegalStateException("Id ya asignado"); idConsultor = Dominio.positivo(id,"id"); }
    public int getIdConsultor() { return idConsultor; }
    public String getUsuario() { return usuario; }
    public String getApellido() { return apellido; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public boolean isActivo() { return activo; }
    public boolean estaActivo() { return activo; }
}
