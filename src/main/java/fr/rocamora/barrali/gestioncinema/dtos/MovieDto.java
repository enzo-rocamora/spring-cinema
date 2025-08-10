package fr.rocamora.barrali.gestioncinema.dtos;

import fr.rocamora.barrali.gestioncinema.entities.Session;
import lombok.*;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
public class MovieDto {
    private Long visa;
    private String name;
    private String duration;
    private Date releaseDate;
    private String synopsis;
    private String posterFileName;
    private List<SessionSummaryDto> sessions;
}