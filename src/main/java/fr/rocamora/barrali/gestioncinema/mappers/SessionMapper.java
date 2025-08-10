package fr.rocamora.barrali.gestioncinema.mappers;

import fr.rocamora.barrali.gestioncinema.dtos.SessionDto;
import fr.rocamora.barrali.gestioncinema.entities.Session;

import java.util.List;
import java.util.stream.Collectors;

public class SessionMapper {
    public static SessionDto toDto(Session session) {
        if (session == null) return null;
        return SessionDto.builder()
                .movieId(session.getMovie() != null ? session.getMovie().getVisa() : null)
                .hallId(session.getHall() != null ? session.getHall().getId() : null)
                .date(session.getDate())
                .build();
    }

    public static Session toEntity(SessionDto sessionDto) {
        if (sessionDto == null) return null;
        Session session = new Session();
        session.setDate(sessionDto.getDate());
        return session;
        // Movie and Hall will be set in the service layer
    }

    public static List<SessionDto> toDtos(List<Session> sessions) {
        if (sessions == null) return null;
        return sessions.stream()
                .map(SessionMapper::toDto)
                .collect(Collectors.toList());
    }

    public static List<Session> toEntities(List<SessionDto> sessionDtos) {
        if (sessionDtos == null) return null;
        return sessionDtos.stream()
                .map(SessionMapper::toEntity)
                .collect(Collectors.toList());
    }
}
