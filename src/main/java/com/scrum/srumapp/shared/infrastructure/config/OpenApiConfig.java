package com.scrum.srumapp.shared.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        
        return new OpenAPI()
                .info(new Info()
                        .title("Scrum Application API")
                        .version("1.0.0")
                        .description("""
                                RESTful API for Scrum project management application.
                                
                                ## Features
                                - User authentication and authorization
                                - Project management with auto-inscription
                                - Product backlog and user story management
                                - Task management with assignment and status tracking
                                - Sprint management with burndown charts
                                - Team velocity metrics
                                - History tracking for tasks and user stories
                                
                                ## Authentication
                                All endpoints (except `/auth/**`) require JWT authentication.
                                Use the `/auth/login` endpoint to obtain a JWT token, then include it in the Authorization header:
                                ```
                                Authorization: Bearer <your-token>
                                ```
                                
                                ## Roles
                                - **PRODUCT_OWNER**: Can create projects, manage product backlog, user stories, and epics
                                - **SCRUM_MASTER**: Can manage sprints, assign tasks, and track progress
                                - **DEVELOPER**: Can view and update assigned tasks
                                
                                ## Project Membership
                                Most operations require project membership. Users are automatically added as members when they create a project.
                                """)
                        .contact(new Contact()
                                .name("Scrum App Team")
                                .email("support@scrumapp.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token obtained from /auth/login endpoint")));
    }

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("scrum-api")
                .pathsToMatch("/**")
                .packagesToScan("com.scrum.srumapp")
                .pathsToExclude("/error")
                .build();
    }
}
