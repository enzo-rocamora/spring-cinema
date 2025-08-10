package fr.rocamora.barrali.gestioncinema.repositories;

import fr.rocamora.barrali.gestioncinema.entities.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
}
