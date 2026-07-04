package br.com.levimarques.banco_digital.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Banco Digital API")
                        .description("API REST simplificada para transferências entre contas e consulta de movimentações.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Levi Marques")));
    }
}
