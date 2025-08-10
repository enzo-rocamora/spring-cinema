package fr.rocamora.barrali.gestioncinema.repositories;

import fr.rocamora.barrali.gestioncinema.entities.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionRepository extends JpaRepository<Session, Session.SessionId> {

}
