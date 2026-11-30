package com.ecommerce.vuelos.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

// El mail sale en otro hilo para no demorar el checkout
@Configuration
@EnableAsync
public class AsyncConfig {
}
