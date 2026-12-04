package com.itic.tp_itic_cinema;

import com.itic.tp_itic_cinema.model.Catalogue;
import com.itic.tp_itic_cinema.repository.CatalogueRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TpIticCinemaApplication {

    public static void main(String[] args) {
        SpringApplication.run(TpIticCinemaApplication.class, args);
    }

    @Bean
    CommandLineRunner initCatalogue(CatalogueRepository catalogueRepository) {
        return args -> {
            if (catalogueRepository.count() == 0) {
                catalogueRepository.save(new Catalogue());
            }
        };
    }
}
