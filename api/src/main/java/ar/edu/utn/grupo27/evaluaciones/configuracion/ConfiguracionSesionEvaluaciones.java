package ar.edu.utn.grupo27.evaluaciones.configuracion;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.util.HttpSessionMutexListener;
@Configuration
public class ConfiguracionSesionEvaluaciones {
    @Bean ServletListenerRegistrationBean<HttpSessionMutexListener> mutexSesionEvaluaciones(){return new ServletListenerRegistrationBean<>(new HttpSessionMutexListener());}
}
