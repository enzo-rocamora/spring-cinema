package fr.rocamora.barrali.gestioncinema.services;

import fr.rocamora.barrali.gestioncinema.dtos.SessionDto;
import java.util.List;
import java.util.Date;

public interface ISessionService {
    List<SessionDto> getAllSessions();
    SessionDto getSessionById(Long movieId, Long hallId, Date date);
    SessionDto saveSession(SessionDto sessionDto);
    void deleteSession(Long movieId, Long hallId, Date date);
    SessionDto updateSession(Long movieId, Long hallId, Date date, SessionDto sessionDto);
    List<SessionDto> getSessionsByHallAndDate(Long hallId, Date date);
}