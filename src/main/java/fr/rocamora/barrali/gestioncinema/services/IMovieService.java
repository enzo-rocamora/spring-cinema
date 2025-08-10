package fr.rocamora.barrali.gestioncinema.services;

import fr.rocamora.barrali.gestioncinema.dtos.MovieDto;
import fr.rocamora.barrali.gestioncinema.entities.Movie;

import java.util.List;

public interface IMovieService {
    //CRUD
    List<MovieDto> getAllMovies();
    MovieDto getMovieById(Long id);
    MovieDto saveMovie(MovieDto movieDto);  // Changed from Movie to MovieDto
    void deleteMovie(Long id);
    MovieDto updateMovie(Long id, MovieDto movieDto);
}
