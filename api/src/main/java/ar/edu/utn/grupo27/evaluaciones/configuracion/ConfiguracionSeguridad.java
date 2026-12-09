package ar.edu.utn.grupo27.evaluaciones.configuracion;

import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioAutenticacion;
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
    // Cadena exclusiva: un ingreso de candidato nunca se deriva al proveedor LDAP.
    @Bean @Order(1)
    SecurityFilterChain ingresoCandidato(HttpSecurity http,ProveedorAutenticacionCandidato proveedor) throws Exception {
        return http.securityMatcher(new AntPathRequestMatcher("/login-candidato","POST"))
            .authenticationManager(new ProviderManager(proveedor))
            .authorizeHttpRequests(a->a.anyRequest().permitAll())
            .formLogin(f->f.loginPage("/login").loginProcessingUrl("/login-candidato")
                .usernameParameter("nroDocumento").passwordParameter("clave")
                .authenticationDetailsSource(req->new ProveedorAutenticacionCandidato.DatosIngreso(req.getParameter("tipoDocumento"),req.getRemoteAddr()))
                .successHandler((req,res,auth)->res.sendRedirect(req.getContextPath()+"/cuestionario"))
                .failureHandler((req,res,error)->{
                    var s=req.getSession(false);if(s!=null)s.invalidate();
                    res.sendRedirect(req.getContextPath()+(error instanceof BadCredentialsException?"/login?errorCandidato":"/login?servicioCandidato"));
                }))
            .sessionManagement(s->s.sessionFixation(f->f.newSession()))
            .headers(h->h.contentSecurityPolicy(c->c.policyDirectives(CSP)))
            .build();
    }
    @Bean @Order(2)
    SecurityFilterChain seguridad(HttpSecurity http, ProveedorAutenticacionConsultor proveedor,
                                  ServicioAutenticacion servicio) throws Exception {
        return http.authenticationManager(new ProviderManager(proveedor))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/login", "/css/**", "/js/**", "/verificar").permitAll()
                .requestMatchers(HttpMethod.POST, "/login").permitAll()
                .requestMatchers("/").hasAnyRole("CONSULTOR","CANDIDATO")
                .requestMatchers("/cuestionario", "/cuestionario/**", "/api/cuestionario", "/api/cuestionario/**").hasRole("CANDIDATO")
                .anyRequest().hasRole("CONSULTOR"))
            .formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login")
                .usernameParameter("usuario").passwordParameter("contrasenia")
                .successHandler((req, res, auth) -> {
                    var principal = (PrincipalConsultor) auth.getPrincipal();
                    req.getSession().setAttribute("g27.sesion.negocio", new VinculoSesion(servicio, principal.sesion()));
                    res.sendRedirect(req.getContextPath()+"/inicio");
                })
                .failureHandler((req,res,error) -> {
                    var s=req.getSession(false);if(s!=null)s.invalidate();
                    res.sendRedirect(req.getContextPath()+
                    (error instanceof BadCredentialsException ? "/login?error" : "/login?servicio"));
                }))
            .sessionManagement(s -> s.sessionFixation(f -> f.newSession()))
            .logout(s -> s.logoutUrl("/logout").invalidateHttpSession(true).clearAuthentication(true)
                .deleteCookies("JSESSIONID").logoutSuccessUrl("/login?salida"))
            .headers(h -> h.contentSecurityPolicy(c -> c.policyDirectives(CSP)))
            .build(); // CSRF activado en ambas cadenas.
    }
}
