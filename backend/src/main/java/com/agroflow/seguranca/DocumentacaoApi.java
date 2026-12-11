package com.agroflow.seguranca;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.*;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import org.springframework.context.annotation.Configuration;

@Configuration
@SecurityScheme(name="token",type=SecuritySchemeType.HTTP,scheme="bearer",bearerFormat="JWT")
@OpenAPIDefinition(security=@SecurityRequirement(name="token"))
public class DocumentacaoApi {}
