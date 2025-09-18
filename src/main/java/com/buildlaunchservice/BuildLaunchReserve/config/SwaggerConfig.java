package com.buildlaunchservice.BuildLaunchReserve.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class SwaggerConfig {

    @Bean
    public OpenAPI buildLaunchReserveApi() {

        return new OpenAPI()
                .info(new Info()
                        .title("빌드/론치 Reserve API 명세서")
                        .description("LG CNS 빌드/론치 센터 통합예약시스템 API 명세서"));
    }
}
