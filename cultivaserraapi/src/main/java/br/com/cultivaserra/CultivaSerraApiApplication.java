package br.com.cultivaserra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CultivaSerraApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CultivaSerraApiApplication.class, args);
    }
}
