package fr.rocamora.barrali.gestioncinema.dtos;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
public class HallDto {
    private Long id;
    private String name;
    private List<SessionSummaryDto> sessions;  // Changed from List<Long>
}
