package es.etg.daw.dawes.addcar.coche.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    public static final String API_TITLE = "API de ADDcar";
    public static final String API_DESCRIPTION = "API REST para la gestión de un concesionario de coches";
    public static final String API_CONTACT = "Equipo ADDcar";
    private static final String PROP_VERSION = "${api.version}";

    @Bean
    public OpenAPI openAPI(@Value(PROP_VERSION) String version) {
        return new OpenAPI().info(new Info()
                .title(API_TITLE)
                .version(version)
                .description(API_DESCRIPTION)
                .contact(new Contact().name(API_CONTACT)));
    }
}