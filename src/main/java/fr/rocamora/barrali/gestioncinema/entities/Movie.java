package fr.rocamora.barrali.gestioncinema.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@ToString
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long visa;

    private String name;
    private String duration;
    private Date releaseDate;
    private String synopsis;
    private String posterFileName;

    @OneToMany(mappedBy = "id.movie")  // Changed from "movie" to "id.movie"
    private List<Session> sessions;
}