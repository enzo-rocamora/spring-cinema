package fr.rocamora.barrali.gestioncinema.dtos;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class SessionSummaryDto {
    private Long movieId;  // or movieVisa
    private Long hallId;
    private Date date;
}
