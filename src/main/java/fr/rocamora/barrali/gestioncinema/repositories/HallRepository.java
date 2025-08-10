package fr.rocamora.barrali.gestioncinema.repositories;

import fr.rocamora.barrali.gestioncinema.entities.Hall;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HallRepository extends JpaRepository<Hall, Long> {
}
