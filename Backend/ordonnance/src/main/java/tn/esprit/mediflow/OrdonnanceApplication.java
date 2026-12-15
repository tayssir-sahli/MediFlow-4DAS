package tn.esprit.mediflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class OrdonnanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrdonnanceApplication.class, args);
    }

}
