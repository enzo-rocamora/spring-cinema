package fr.rocamora.barrali.gestioncinema.services;

import fr.rocamora.barrali.gestioncinema.dtos.MovieDto;
import fr.rocamora.barrali.gestioncinema.entities.Movie;
import fr.rocamora.barrali.gestioncinema.mappers.MovieMapper;
import fr.rocamora.barrali.gestioncinema.repositories.MovieRepository;
import fr.rocamora.barrali.gestioncinema.repositories.SessionRepository;
import fr.rocamora.barrali.gestioncinema.exceptionHandler.ResourceNotFoundException;
import fr.rocamora.barrali.gestioncinema.exceptionHandler.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MovieServiceImpl implements IMovieService {

    private final MovieRepository movieRepository;
    private final SessionRepository sessionRepository;

    @Autowired
    public MovieServiceImpl(MovieRepository movieRepository, SessionRepository sessionRepository) {
        this.movieRepository = movieRepository;
        this.sessionRepository = sessionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieDto> getAllMovies() {
        List<Movie> movies = movieRepository.findAll();
        if (movies.isEmpty()) {
            throw new ResourceNotFoundException("No movies found in the database");
        }
        return MovieMapper.toDtos(movies);
    }

    @Override
    @Transactional(readOnly = true)
    public MovieDto getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        return MovieMapper.toDto(movie);
    }

    @Override
    @Transactional
    public MovieDto saveMovie(MovieDto movieDto) {
        validateMovieData(movieDto);
        Movie movie = MovieMapper.toEntity(movieDto);
        return MovieMapper.toDto(movieRepository.save(movie));
    }

    @Override
    @Transactional
    public void deleteMovie(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));

        // Vérifier si le film est utilisé dans des sessions
        if (!movie.getSessions().isEmpty()) {
            throw new BusinessException("Cannot delete movie with id: " + id + " as it is associated with existing sessions", "409");
        }

        movieRepository.deleteById(id);
    }

    @Override
    @Transactional
    public MovieDto updateMovie(Long id, MovieDto movieDto) {
        validateMovieData(movieDto);

        Movie existingMovie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));

        Movie movieData = MovieMapper.toEntity(movieDto);

        updateMovieFields(existingMovie, movieData);

        return MovieMapper.toDto(movieRepository.save(existingMovie));
    }

    private void validateMovieData(MovieDto movieDto) {
        if (movieDto == null) {
            throw new BusinessException("Movie data cannot be null", "404");
        }
        if (movieDto.getName() == null || movieDto.getName().trim().isEmpty()) {
            throw new BusinessException("Movie name cannot be empty", "404");
        }
        if (movieDto.getDuration() == null || movieDto.getDuration().trim().isEmpty()) {
            throw new BusinessException("Movie duration cannot be empty", "404");
        }
        if (movieDto.getReleaseDate() == null) {
            throw new BusinessException("Release date cannot be null", "404");
        }
    }

    private void updateMovieFields(Movie existingMovie, Movie movieData) {
        existingMovie.setName(movieData.getName());
        existingMovie.setDuration(movieData.getDuration());
        existingMovie.setReleaseDate(movieData.getReleaseDate());
        existingMovie.setSynopsis(movieData.getSynopsis());
        existingMovie.setPosterFileName(movieData.getPosterFileName());
    }
}