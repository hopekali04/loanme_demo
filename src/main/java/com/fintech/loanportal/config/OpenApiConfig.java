package com.fintech.loanportal.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("LoanMe API")
                .version("1.0")
                .description("Sign in with POST /api/auth/login first. The session cookie is then sent with every call."));
    }
}
