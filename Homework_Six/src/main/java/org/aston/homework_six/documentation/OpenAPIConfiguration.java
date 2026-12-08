package org.aston.homework_six.documentation;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class OpenAPIConfiguration {
    private final Environment environment;

    public OpenAPIConfiguration(Environment environment) {
        this.environment = environment;
    }

    @Bean
    public OpenAPI defineOpenAPI() {
        Info info = new Info()
                .title("Системное API для управления пользователями.")
                .version("1.0")
                .description("Это API предоставляет эндпоинты для управления пользователями программы.");

        return new OpenAPI().info(info);
    }
}
