package js.deichmann.bistroapi.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {
    @Bean
    public OpenAPI myOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Bistro API")
                        .version("1.0")
                        .description("API to place and receive orders and products")
                        .contact(new Contact().name("Jonas Scholten").email("jonas.scholten@example.com")));
    }
}