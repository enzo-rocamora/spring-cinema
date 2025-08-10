package fr.rocamora.barrali.gestioncinema;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GestionCinemaApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionCinemaApplication.class, args);
    }
    private TestDataProject testDataPopulator;

    @Autowired
    public GestionCinemaApplication(TestDataProject testDataPopulator) {
        this.testDataPopulator = testDataPopulator;
    }

    @PostConstruct
    public void init() {
        testDataPopulator.populateTestData();
    }
}
