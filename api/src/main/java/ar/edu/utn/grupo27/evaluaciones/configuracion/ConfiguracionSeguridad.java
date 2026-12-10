package ar.edu.utn.grupo27.evaluaciones.configuracion;

import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioAutenticacion;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
public class ConfiguracionSeguridad {
    private static final String CSP="default-src 'self'; frame-ancestors 'none'; form-action 'self'; base-uri 'none'";
    // El cliente Next solicita JSON; los formularios HTML conservan sus redirecciones.
    private static boolean json(HttpServletRequest req) {
        String accept=req.getHeader("Accept");
        return accept!=null && accept.contains("application/json");
    }
    private static void respuesta(HttpServletResponse res,int estado,String cuerpo) throws IOException {
        res.setStatus(estado);res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control","no-store");res.getWriter().write(cuerpo);
    }
    private static void denegado(HttpServletRequest req,HttpServletResponse res,
                                org.springframework.security.access.AccessDeniedException ex) throws IOException, jakarta.servlet.ServletException {
        if(json(req)) respuesta(res,403,"{\"codigo\":\"PROHIBIDO\",\"mensaje\":\"Acceso denegado o token CSRF invalido.\"}");
        else new AccessDeniedHandlerImpl().handle(req,res,ex);
    }
    private static void fallo(HttpServletRequest req,HttpServletResponse res,
                              org.springframework.security.core.AuthenticationException error,boolean candidato) throws IOException {
        var s=req.getSession(false);if(s!=null)s.invalidate();
        boolean invalido=error instanceof BadCredentialsException;
        if(json(req)) respuesta(res,invalido?401:503,invalido
            ? (candidato?"{\"codigo\":\"CREDENCIALES\",\"mensaje\":\"Los datos ingresados no son validos o no existe un cuestionario para el Candidato\"}":"{\"codigo\":\"CREDENCIALES\",\"mensaje\":\"El usuario o la contrasena no son validos\"}")
            : "{\"codigo\":\"SERVICIO\",\"mensaje\":\"No se pudo iniciar sesion. Intenta nuevamente mas tarde.\"}");
        else res.sendRedirect(req.getContextPath()+(candidato?(invalido?"/login?errorCandidato":"/login?servicioCandidato"):(invalido?"/login?error":"/login?servicio")));
    }
    // Cadena exclusiva: un ingreso de candidato nunca se deriva al proveedor LDAP.
    @Bean @Order(1)
    SecurityFilterChain ingresoCandidato(HttpSecurity http,ProveedorAutenticacionCandidato proveedor) throws Exception {
        return http.securityMatcher(new AntPathRequestMatcher("/login-candidato","POST"))
            .authenticationManager(new ProviderManager(proveedor))
            .authorizeHttpRequests(a->a.anyRequest().permitAll())
            .formLogin(f->f.loginPage("/login").loginProcessingUrl("/login-candidato")
                .usernameParameter("nroDocumento").passwordParameter("clave")
                .authenticationDetailsSource(req->new ProveedorAutenticacionCandidato.DatosIngreso(req.getParameter("tipoDocumento"),req.getRemoteAddr()))
                .successHandler((req,res,auth)->{
                    if(json(req)) respuesta(res,200,"{\"rol\":\"CANDIDATO\"}");
                    else res.sendRedirect(req.getContextPath()+"/cuestionario");
                })
                .failureHandler((req,res,error)->fallo(req,res,error,true)))
            .exceptionHandling(e->e.accessDeniedHandler(ConfiguracionSeguridad::denegado))
            .sessionManagement(s->s.sessionFixation(f->f.newSession()))
            .headers(h->h.contentSecurityPolicy(c->c.policyDirectives(CSP)))
            .build();
    }
    @Bean @Order(2)
    SecurityFilterChain seguridad(HttpSecurity http, ProveedorAutenticacionConsultor proveedor,
                                  ServicioAutenticacion servicio) throws Exception {
        return http.authenticationManager(new ProviderManager(proveedor))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/login", "/css/**", "/js/**", "/verificar", "/api/auth/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/login").permitAll()
                .requestMatchers(HttpMethod.GET,"/api/auth/sesion").hasAnyRole("CONSULTOR","CANDIDATO")
                .requestMatchers("/").hasAnyRole("CONSULTOR","CANDIDATO")
                .requestMatchers("/cuestionario", "/cuestionario/**", "/api/cuestionario", "/api/cuestionario/**").hasRole("CANDIDATO")
                .anyRequest().hasRole("CONSULTOR"))
            .formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login")
                .usernameParameter("usuario").passwordParameter("contrasenia")
                .successHandler((req, res, auth) -> {
                    var principal = (PrincipalConsultor) auth.getPrincipal();
                    req.getSession().setAttribute("g27.sesion.negocio", new VinculoSesion(servicio, principal.sesion()));
                    if(json(req)) respuesta(res,200,"{\"rol\":\"CONSULTOR\"}");
                    else res.sendRedirect(req.getContextPath()+"/inicio");
                })
                .failureHandler((req,res,error) -> fallo(req,res,error,false)))
            .exceptionHandling(e->e.authenticationEntryPoint((req,res,error)->{
                if(json(req)) respuesta(res,401,"{\"codigo\":\"NO_AUTENTICADO\",\"mensaje\":\"Inicia sesion.\"}");
                else new LoginUrlAuthenticationEntryPoint("/login").commence(req,res,error);
            }).accessDeniedHandler(ConfiguracionSeguridad::denegado))
            .sessionManagement(s -> s.sessionFixation(f -> f.newSession()))
            .logout(s -> s.logoutUrl("/logout").invalidateHttpSession(true).clearAuthentication(true)
                .deleteCookies("JSESSIONID").logoutSuccessHandler((req,res,auth)->{
                    if(json(req)) {res.setStatus(204);res.setHeader("Cache-Control","no-store");}
                    else res.sendRedirect(req.getContextPath()+"/login?salida");
                }))
            .headers(h -> h.contentSecurityPolicy(c -> c.policyDirectives(CSP)))
            .build(); // CSRF activado en ambas cadenas.
    }
}
