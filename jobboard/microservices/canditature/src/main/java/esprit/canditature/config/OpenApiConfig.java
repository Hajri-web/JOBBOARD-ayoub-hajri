package esprit.canditature.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI canditatureOpenApi(@Value("${server.port:8085}") String port) {
        return new OpenAPI()
                .info(new Info()
                        .title("Canditature Microservice API")
                        .version("1.0.0")
                        .description("Candidatures à des offres. Vérifie le candidat (CANDIDAT) et l'offre (JOB) "
                                + "par OpenFeign, en les retrouvant par leur nom dans Eureka."))
                .servers(List.of(new Server().url("http://localhost:" + port).description("Local")));
    }
}
