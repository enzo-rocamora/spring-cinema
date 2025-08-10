package fr.rocamora.barrali.gestioncinema.mappers;

import fr.rocamora.barrali.gestioncinema.dtos.MovieDto;
import fr.rocamora.barrali.gestioncinema.dtos.SessionSummaryDto;
import fr.rocamora.barrali.gestioncinema.entities.Movie;
import fr.rocamora.barrali.gestioncinema.entities.Session;

import java.util.List;
import java.util.stream.Collectors;

public class MovieMapper {
    public static MovieDto toDto(Movie movie) {
        if (movie == null) return null;

        List<SessionSummaryDto> sessionSummaries = null;
        if (movie.getSessions() != null) {
            sessionSummaries = movie.getSessions().stream()
                    .map(session -> SessionSummaryDto.builder()
                            .movieId(session.getMovie().getVisa())
                            .hallId(session.getHall().getId())
                            .date(session.getDate())
                            .build())
                    .collect(Collectors.toList());
        }

        return MovieDto.builder()
                .visa(movie.getVisa())
                .name(movie.getName())
                .duration(movie.getDuration())
                .releaseDate(movie.getReleaseDate())
                .synopsis(movie.getSynopsis())
                .posterFileName(movie.getPosterFileName())
                .sessions(sessionSummaries)
                .build();
    }

    public static Movie toEntity(MovieDto movieDto) {
        if (movieDto == null) return null;
        return Movie.builder()
                .visa(movieDto.getVisa())
                .name(movieDto.getName())
                .duration(movieDto.getDuration())
                .releaseDate(movieDto.getReleaseDate())
                .synopsis(movieDto.getSynopsis())
                .posterFileName(movieDto.getPosterFileName())
                .build();
    }

    public static List<MovieDto> toDtos(List<Movie> movies) {
        if (movies == null) return null;
        return movies.stream().map(MovieMapper::toDto).collect(Collectors.toList());
    }

    public static List<Movie> toEntities(List<MovieDto> movieDtos) {
        if (movieDtos == null) return null;
        return movieDtos.stream().map(MovieMapper::toEntity).collect(Collectors.toList());
    }
}
