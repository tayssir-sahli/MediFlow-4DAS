package com.mediflow.notification.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/** Séparé de la classe principale pour que les tests @WebMvcTest ne chargent pas Feign. */
@Configuration
@EnableFeignClients(basePackages = "com.mediflow.notification.client")
public class FeignConfig {
}
