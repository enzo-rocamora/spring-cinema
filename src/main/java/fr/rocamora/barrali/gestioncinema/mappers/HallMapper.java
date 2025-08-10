package fr.rocamora.barrali.gestioncinema.mappers;

import fr.rocamora.barrali.gestioncinema.dtos.HallDto;
import fr.rocamora.barrali.gestioncinema.dtos.SessionSummaryDto;
import fr.rocamora.barrali.gestioncinema.entities.Hall;
import fr.rocamora.barrali.gestioncinema.entities.Session;

import java.util.List;
import java.util.stream.Collectors;

public class HallMapper {
    public static HallDto toDto(Hall hall) {
        if (hall == null) return null;

        List<SessionSummaryDto> sessionSummaries = null;
        if (hall.getSessions() != null) {
            sessionSummaries = hall.getSessions().stream()
                    .map(session -> SessionSummaryDto.builder()
                            .movieId(session.getMovie().getVisa())
                            .hallId(session.getHall().getId())
                            .date(session.getDate())
                            .build())
                    .collect(Collectors.toList());
        }

        return HallDto.builder()
                .id(hall.getId())
                .name(hall.getName())
                .sessions(sessionSummaries)
                .build();
    }

    public static Hall toEntity(HallDto hallDto) {
        if (hallDto == null) return null;
        return Hall.builder()
                .id(hallDto.getId())
                .name(hallDto.getName())
                .build();
    }


    public static List<HallDto> toDtos(List<Hall> halls) {
        if (halls == null) return null;
        return halls.stream().map(HallMapper::toDto).collect(Collectors.toList());
    }

    public static List<Hall> toEntities(List<HallDto> hallDtos) {
        if (hallDtos == null) return null;
        return hallDtos.stream().map(HallMapper::toEntity).collect(Collectors.toList());
    }
}
