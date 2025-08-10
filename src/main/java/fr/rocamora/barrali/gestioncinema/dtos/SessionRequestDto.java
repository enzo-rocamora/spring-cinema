package fr.rocamora.barrali.gestioncinema.dtos;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SessionRequestDto {
    private Long movieId;
    private Long hallId;
    private String dateStr;  // Format: "dd/MM/yyyy-HH:mm"
}