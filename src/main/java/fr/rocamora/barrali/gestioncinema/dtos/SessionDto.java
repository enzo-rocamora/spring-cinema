package fr.rocamora.barrali.gestioncinema.dtos;

import lombok.*;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
public class SessionDto {
    private Long movieId;
    private Long hallId;
    private Date date;
}