package com.mediflow.dossier.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "com.mediflow.dossier.client")
public class FeignConfig {
}
