package citic.famc.evaluation.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(
        info = @Info(
                title = "评价指标体系 API",
                version = "1.0.0",
                description = "系统好不好评价指标体系 - RESTful API 文档"
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "本地开发环境"),
                @Server(url = "http://dev.example.com", description = "开发环境"),
                @Server(url = "http://prod.example.com", description = "生产环境")
        },
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class SpringDocConfig {
}
