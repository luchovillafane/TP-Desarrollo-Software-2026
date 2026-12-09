package ar.edu.utn.grupo27.evaluaciones.configuracion;

import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/** Un solo administrador para el DataSource que utiliza JdbcTemplate. */
@Configuration(proxyBeanMethods = false)
@EnableTransactionManagement
public class ConfiguracionTransacciones {
    @Bean
    public JdbcTransactionManager transactionManager(DataSource dataSource) {
        var gestor = new JdbcTransactionManager(dataSource);
        gestor.setValidateExistingTransaction(true);
        gestor.setEnforceReadOnly(true);
        return gestor;
    }
}
