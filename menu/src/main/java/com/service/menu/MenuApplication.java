package com.service.menu;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableCaching
public class MenuApplication {

	public static void main(String[] args) {
		SpringApplication.run(MenuApplication.class, args);
	}

	@Bean
    CommandLineRunner checkCacheManager(CacheManager cacheManager) {
        return args -> {
            System.out.println("================================");
            System.out.println("CacheManager = " + cacheManager);
            System.out.println("Food Cache   = " + cacheManager.getCache("food"));
            System.out.println("================================");
        };
    }

}
