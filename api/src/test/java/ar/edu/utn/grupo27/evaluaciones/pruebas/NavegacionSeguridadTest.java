package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.*;
import ar.edu.utn.grupo27.evaluaciones.controladores.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioAutenticacion;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioAutenticacionCandidato;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.web.util.HtmlUtils;
import org.hamcrest.Matcher;
import java.nio.charset.StandardCharsets;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba de integración MVC/seguridad; sin conexiones LDAP, IA ni SQL. */
@WebMvcTest(controllers={AutenticacionController.class,PreguntasController.class,GeneracionPreguntasController.class,OrdenMeritoController.class,EvaluacionesController.class,CuestionariosController.class})
@Import({ConfiguracionSeguridad.class,ProveedorAutenticacionConsultor.class,ProveedorAutenticacionCandidato.class})
class NavegacionSeguridadTest {
    @Autowired MockMvc mvc;
    @MockitoBean ServicioAutenticacion servicio;
    @MockitoBean ServicioAutenticacionCandidato candidatos;
    @MockitoBean GestorPreguntas preguntas;
    @MockitoBean GestorGeneracionPreguntas ia;
    @MockitoBean GeneradorReportes reportes;
    @MockitoBean GestorEvaluaciones evaluaciones;
    @MockitoBean GestorCuestionarios cuestionarios;
    @MockitoBean ExportadorClavesExcel exportador;

    private Sesion sesionNegocio(){return new Sesion(123,OffsetDateTime.now(),null,true,new Consultor(1,"consultor","PRUEBA","CONSULTOR",null,true));}
    private MockHttpSession ingresar(Sesion s) throws Exception {
        when(servicio.autenticarConsultor("CONSULTOR","ClavePrueba")).thenReturn(s);
        var r=mvc.perform(post("/login").secure(true).with(csrf()).param("usuario","CONSULTOR").param("contrasenia","ClavePrueba"))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/inicio")).andReturn();
        var sesion=(MockHttpSession)r.getRequest().getSession(false);
        assertNotNull(sesion);return sesion;
    }
    @Test void rutasPrivadasYLoginPublico() throws Exception {
        mvc.perform(get("/login").secure(true)).andExpect(status().isOk()).andExpect(content().string(containsString("name=\"_csrf\"")))
            .andExpect(content().string(not(containsString("@@CSRF_VALOR@@"))));
        for(String ruta:List.of("/inicio","/preguntas","/orden-merito","/api/preguntas","/api/orden-merito/puestos","/evaluaciones","/api/evaluaciones/candidatos","/cuestionario","/api/cuestionario/bloque"))
            mvc.perform(get(ruta).secure(true)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        verifyNoInteractions(preguntas,reportes);
    }
    @Test void loginCorrectoNavegaPorAmbosModulos() throws Exception {
        var sesion=ingresar(sesionNegocio());
        mvc.perform(get("/inicio").secure(true).session(sesion)).andExpect(status().isOk())
            .andExpect(content().string(containsString("href=\"/preguntas\""))).andExpect(content().string(containsString("href=\"/orden-merito\"")));
        mvc.perform(get("/preguntas").secure(true).session(sesion)).andExpect(status().isOk()).andExpect(content().string(containsString("preguntas-baja.js")))
            .andExpect(content().string(not(containsString("@@CSRF_VALOR@@"))));
        mvc.perform(get("/orden-merito").secure(true).session(sesion)).andExpect(status().isOk()).andExpect(content().string(containsString("orden-merito.js")));
    }
    @Test void evaluacionesExigeSesionYCsrf() throws Exception {
        var sesion=ingresar(sesionNegocio());
        mvc.perform(get("/evaluaciones").secure(true).session(sesion)).andExpect(status().isOk()).andExpect(content().string(containsString("evaluaciones.js"))).andExpect(content().string(not(containsString("@@CSRF_VALOR@@"))));
        mvc.perform(post("/api/evaluaciones/confirmar").secure(true).session(sesion).contentType("application/json").content("{\"id\":null}")).andExpect(status().isForbidden());
        verifyNoInteractions(evaluaciones);
    }
    @Test void credencialesInvalidas() throws Exception {
        when(servicio.autenticarConsultor("CONSULTOR","incorrecta")).thenThrow(new BadCredentialsException("invalido"));
        mvc.perform(post("/login").secure(true).with(csrf()).param("usuario","CONSULTOR").param("contrasenia","incorrecta"))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?error"));
    }
    @Test void escrituraExigeCsrfYUsaConsultorAutenticado() throws Exception {
        var s=sesionNegocio();var sesion=ingresar(s);
        mvc.perform(delete("/api/preguntas/42").secure(true).session(sesion)).andExpect(status().isForbidden());
        verifyNoInteractions(preguntas);
        mvc.perform(delete("/api/preguntas/42").secure(true).session(sesion).with(csrf().asHeader())).andExpect(status().isNoContent());
        verify(preguntas).eliminar(42,s.getConsultor());
    }
    @Test void logoutInvalidaSesionYNotificaServicio() throws Exception {
        var s=sesionNegocio();var sesion=ingresar(s);
        mvc.perform(post("/logout").secure(true).session(sesion).with(csrf())).andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?salida"));
        assertTrue(sesion.isInvalid());verify(servicio).cerrarSesion(s);
        mvc.perform(get("/inicio").secure(true)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
    }

    @Test void candidatoAutenticadoNoPuedeEntrarComoConsultor() throws Exception {
        when(candidatos.autenticarCandidato("DNI","99000001","DEMO1001")).thenReturn(new PrincipalCandidato(21,31));
        var resultado=mvc.perform(post("/login-candidato").secure(true).with(csrf()).param("tipoDocumento","DNI").param("nroDocumento","99000001").param("clave","DEMO1001"))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/cuestionario")).andReturn();
        var sesion=(MockHttpSession)resultado.getRequest().getSession(false);
        assertNotNull(sesion);
        mvc.perform(get("/cuestionario").secure(true).session(sesion)).andExpect(status().isOk()).andExpect(content().string(containsString("Perfil Candidato")))
            .andExpect(content().string(not(containsString("DEMO1001"))));
        mvc.perform(get("/login").secure(true).session(sesion)).andExpect(redirectedUrl("/cuestionario"));
        for(String ruta:List.of("/inicio","/preguntas","/orden-merito","/evaluaciones","/api/preguntas","/api/evaluaciones/candidatos","/api/orden-merito/puestos"))
            mvc.perform(get(ruta).secure(true).session(sesion)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").secure(true).session(sesion).with(csrf())).andExpect(redirectedUrl("/login?salida"));
        assertTrue(sesion.isInvalid());verifyNoInteractions(servicio,preguntas,evaluaciones,reportes);
        mvc.perform(get("/cuestionario").secure(true)).andExpect(redirectedUrlPattern("**/login"));
    }
    @Test void consultorNoPuedeEntrarAlCuestionario() throws Exception {
        var sesion=ingresar(sesionNegocio());
        mvc.perform(get("/cuestionario").secure(true).session(sesion)).andExpect(status().isForbidden());
        mvc.perform(get("/api/cuestionario/bloque").secure(true).session(sesion)).andExpect(status().isForbidden());
        verifyNoInteractions(candidatos);
    }
    // El HTML protege los caracteres especiales; verificar el texto interpretado,
    // no la representacion de entidades HTML que recibe el navegador.
    private static ResultMatcher mensajeLogin(Matcher<? super String> esperado) {
        return resultado -> assertThat("Texto HTML decodificado del login",
            HtmlUtils.htmlUnescape(resultado.getResponse().getContentAsString(StandardCharsets.UTF_8)), esperado);
    }

    @Test void candidatoInvalidoYCsrf() throws Exception {
        mvc.perform(post("/login-candidato").secure(true).param("tipoDocumento","DNI").param("nroDocumento","1").param("clave","DEMO1001"))
            .andExpect(status().isForbidden());verifyNoInteractions(candidatos);
        when(candidatos.autenticarCandidato("DNI","1","DEMO1001")).thenThrow(new BadCredentialsException("invalido"));
        mvc.perform(post("/login-candidato").secure(true).with(csrf()).param("tipoDocumento","DNI").param("nroDocumento","1").param("clave","DEMO1001"))
            .andExpect(redirectedUrl("/login?errorCandidato"));
        mvc.perform(get("/login?errorCandidato").secure(true)).andExpect(status().isOk())
            .andExpect(mensajeLogin(containsString(ServicioAutenticacionCandidato.MENSAJE_INVALIDO)))
            .andExpect(content().string(not(containsString("DEMO1001"))));
        mvc.perform(get("/login").secure(true).param("errorCandidato",""))
            .andExpect(status().isOk()).andExpect(mensajeLogin(containsString(ServicioAutenticacionCandidato.MENSAJE_INVALIDO)));
        mvc.perform(get("/login").secure(true)).andExpect(status().isOk())
            .andExpect(mensajeLogin(not(containsString(ServicioAutenticacionCandidato.MENSAJE_INVALIDO))));
        mvc.perform(get("/login?error").secure(true)).andExpect(status().isOk())
            .andExpect(mensajeLogin(containsString("El usuario o la contraseña no son válidos")));
        verifyNoInteractions(servicio);
    }
    @Test void apiCuestionarioExigeCsrfYUsaIdentidadDeSesion() throws Exception {
        var identidad=new PrincipalCandidato(21,31);
        when(candidatos.autenticarCandidato("DNI","99000001","DEMO1001")).thenReturn(identidad);
        var r=mvc.perform(post("/login-candidato").secure(true).with(csrf()).param("tipoDocumento","DNI").param("nroDocumento","99000001").param("clave","DEMO1001")).andExpect(status().is3xxRedirection()).andReturn();
        var sesion=(MockHttpSession)r.getRequest().getSession(false);
        var v=new GestorCuestionarios.Vista("ACTIVO","DEMO","PUESTO","Instrucciones",0,0,0,List.of(),3600,0,3,null);
        when(cuestionarios.obtenerCuestionario(identidad,null)).thenReturn(v);
        mvc.perform(post("/api/cuestionario/estado").secure(true).session(sesion)).andExpect(status().isForbidden());
        verifyNoInteractions(cuestionarios);
        mvc.perform(post("/api/cuestionario/estado").secure(true).session(sesion).with(csrf())).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ACTIVO"));
        verify(cuestionarios).obtenerCuestionario(identidad,null);
        var consultor=ingresar(sesionNegocio());
        mvc.perform(post("/api/cuestionario/estado").secure(true).session(consultor).with(csrf())).andExpect(status().isForbidden());
    }
    @Test void apiConsultorTokenRealSesionYLogout() throws Exception {
        var inicio=mvc.perform(get("/api/auth/csrf").secure(true).accept("application/json"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.headerName").value("X-CSRF-TOKEN")).andReturn();
        var token=new com.fasterxml.jackson.databind.ObjectMapper().readTree(inicio.getResponse().getContentAsString()).get("token").asText();
        var previa=(MockHttpSession)inicio.getRequest().getSession(false);
        assertNotNull(previa);
        var negocio=sesionNegocio();
        when(servicio.autenticarConsultor("CONSULTOR","ClavePrueba")).thenReturn(negocio);
        var login=mvc.perform(post("/login").secure(true).session(previa).accept("application/json")
                .header("X-CSRF-TOKEN",token).param("usuario","CONSULTOR").param("contrasenia","ClavePrueba"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("CONSULTOR")).andReturn();
        var sesion=(MockHttpSession)login.getRequest().getSession(false);
        mvc.perform(get("/api/auth/sesion").secure(true).session(sesion).accept("application/json"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("CONSULTOR"));
        var nuevo=mvc.perform(get("/api/auth/csrf").secure(true).session(sesion).accept("application/json"))
            .andExpect(status().isOk()).andReturn();
        var tokenNuevo=new com.fasterxml.jackson.databind.ObjectMapper().readTree(nuevo.getResponse().getContentAsString()).get("token").asText();
        mvc.perform(post("/logout").secure(true).session(sesion).accept("application/json").header("X-CSRF-TOKEN",tokenNuevo))
            .andExpect(status().isNoContent());
        assertTrue(sesion.isInvalid());verify(servicio).cerrarSesion(negocio);
        mvc.perform(get("/api/auth/sesion").secure(true).accept("application/json")).andExpect(status().isUnauthorized());
    }
    @Test void apiCandidatoSoloRolCandidato() throws Exception {
        when(candidatos.autenticarCandidato("DNI","99000001","DEMO1001")).thenReturn(new PrincipalCandidato(21,31));
        var login=mvc.perform(post("/login-candidato").secure(true).accept("application/json").with(csrf())
            .param("tipoDocumento","DNI").param("nroDocumento","99000001").param("clave","DEMO1001"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("CANDIDATO")).andReturn();
        var sesion=(MockHttpSession)login.getRequest().getSession(false);
        mvc.perform(get("/api/auth/sesion").secure(true).session(sesion).accept("application/json"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("CANDIDATO"));
        mvc.perform(get("/api/preguntas").secure(true).session(sesion).accept("application/json"))
            .andExpect(status().isForbidden());
        verifyNoInteractions(preguntas,servicio);
    }
    @Test void apiCredencialesInvalidasYCsrfObligatorio() throws Exception {
        mvc.perform(post("/login").secure(true).accept("application/json").param("usuario","CONSULTOR").param("contrasenia","x"))
            .andExpect(status().isForbidden());
        verifyNoInteractions(servicio);
        when(servicio.autenticarConsultor("CONSULTOR","x")).thenThrow(new BadCredentialsException("invalido"));
        mvc.perform(post("/login").secure(true).accept("application/json").with(csrf()).param("usuario","CONSULTOR").param("contrasenia","x"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.codigo").value("CREDENCIALES"));
    }
}
