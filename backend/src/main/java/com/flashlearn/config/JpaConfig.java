package com.flashlearn.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import com.flashlearn.security.JwtProperties;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JpaConfig {
}
