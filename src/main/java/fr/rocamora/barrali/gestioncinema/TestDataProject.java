package fr.rocamora.barrali.gestioncinema;

import fr.rocamora.barrali.gestioncinema.entities.Hall;
import fr.rocamora.barrali.gestioncinema.entities.Session;
import fr.rocamora.barrali.gestioncinema.repositories.HallRepository;
import fr.rocamora.barrali.gestioncinema.repositories.MovieRepository;
import fr.rocamora.barrali.gestioncinema.repositories.SessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.SneakyThrows;
import fr.rocamora.barrali.gestioncinema.entities.Movie;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Arrays;

@Component
public class TestDataProject {

    private final MovieRepository movieRepository;
    private final HallRepository hallRepository;
    private final SessionRepository sessionRepository;

    @Autowired
    public TestDataProject(MovieRepository movieRepository, HallRepository hallRepository, SessionRepository sessionRepository) {
        this.movieRepository = movieRepository;
        this.hallRepository = hallRepository;
        this.sessionRepository = sessionRepository;
    }

    @SneakyThrows
    @Transactional
    public void populateTestData() {
        // Create and save movie first
        Movie movie = Movie.builder()
                .name("Test Movie")
                .synopsis("A test movie description")
                .duration("120 min")
                .releaseDate(new SimpleDateFormat("dd/MM/yyyy").parse("18/11/2024"))
                .posterFileName("no-image.jpg")
                .build();

        movie = movieRepository.save(movie);

        // Create and save hall
        Hall hall = Hall.builder()
                .name("Hall 1")
                .build();

        hall = hallRepository.save(hall);

        // Create sessions with the new structure
        Session session1 = new Session(
                movie,
                hall,
                new SimpleDateFormat("dd/MM/yyyy HH:mm").parse("21/11/2024 14:30")
        );

        Session session2 = new Session(
                movie,
                hall,
                new SimpleDateFormat("dd/MM/yyyy HH:mm").parse("22/11/2024 20:00")
        );

        sessionRepository.saveAll(Arrays.asList(session1, session2));
    }
}