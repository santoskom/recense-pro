package cm.recensepro.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** Métadonnées affichées en tête de Swagger UI et dans le fichier openapi.json. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI recenseProOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Recense Pro API")
                        .version("v1.0.0")
                        .description("""
                                API REST de recensement en ligne des citoyens camerounais pour le BUCREP \
                                (Bureau Central des Recensements et des Études de Population). \
                                Chaque citoyen s'enregistre avec ses informations personnelles et son lieu \
                                de résidence (région, département, arrondissement, quartier).""")
                        .contact(new Contact()
                                .name("Équipe Recense Pro")
                                .email("contact@recensepro.cm")
                                .url("https://github.com/recense-pro"))
                        .license(new License().name("Usage pédagogique")))
                .servers(List.of(new Server().url("http://localhost:8080").description("Serveur local")));
    }
}
