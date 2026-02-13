package com.example.coresecuritystarter.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
@Validated
@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {
    @NotBlank(message = "JWT secret key must not be blank")
    private String jwtSecret = "defaultSecretKeyChangeThisInProductionToSomethingSecure123456";

    @Positive(message = "JWT expiration must be positive")
    private long jwtExpirationMs = 86400000L; // 24 hours

    private String[] publicEndpoints = {"/api/public/**", "/api/auth/**"};

    private boolean enableRequestLogging = true;
}
