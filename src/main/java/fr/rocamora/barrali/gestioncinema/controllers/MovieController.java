package fr.rocamora.barrali.gestioncinema.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.rocamora.barrali.gestioncinema.dtos.MovieDto;
import fr.rocamora.barrali.gestioncinema.services.IMovieService;
import fr.rocamora.barrali.gestioncinema.exceptionHandler.BusinessException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/movies")
@CrossOrigin(origins = "*")
public class MovieController {

    private final IMovieService movieService;
    private static final String UPLOAD_DIR = "src/main/resources/static/posters/";

    @Autowired
    public MovieController(IMovieService movieService) {
        this.movieService = movieService;
        createUploadDirectoryIfNotExists();
    }

    private void createUploadDirectoryIfNotExists() {
        File directory = new File(UPLOAD_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    @GetMapping
    public ResponseEntity<List<MovieDto>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieDto> getMovieById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    @PostMapping
    public ResponseEntity<MovieDto> createMovie(
            @RequestPart(value = "movie", required = true) String movieJson,
            @RequestPart(value = "poster", required = true) MultipartFile poster) throws IOException {

        ObjectMapper mapper = new ObjectMapper();
        MovieDto movieDto = mapper.readValue(movieJson, MovieDto.class);

        String fileName = generateUniqueFileName(poster.getOriginalFilename());
        Path filePath = Paths.get(UPLOAD_DIR + fileName);
        Files.copy(poster.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        movieDto.setPosterFileName(fileName);
        return ResponseEntity.ok(movieService.saveMovie(movieDto));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MovieDto> updateMovie(
            @PathVariable Long id,
            @RequestPart("movie") MovieDto movieDto,
            @RequestPart(value = "poster", required = false) MultipartFile poster) {
        try {
            if (poster != null && !poster.isEmpty()) {
                // Delete old poster if exists
                MovieDto existingMovie = movieService.getMovieById(id);
                if (existingMovie.getPosterFileName() != null) {
                    Files.deleteIfExists(Paths.get(UPLOAD_DIR + existingMovie.getPosterFileName()));
                }

                String fileName = generateUniqueFileName(poster.getOriginalFilename());
                Path filePath = Paths.get(UPLOAD_DIR + fileName);
                Files.copy(poster.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                movieDto.setPosterFileName(fileName);
            } else {
                // Keep existing poster filename if no new poster is provided
                MovieDto existingMovie = movieService.getMovieById(id);
                movieDto.setPosterFileName(existingMovie.getPosterFileName());
            }

            return ResponseEntity.ok(movieService.updateMovie(id, movieDto));
        } catch (IOException e) {
            throw new BusinessException("Failed to update poster: " + e.getMessage(), "POSTER_UPDATE_ERROR");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        try {
            MovieDto movie = movieService.getMovieById(id);
            if (movie.getPosterFileName() != null) {
                Files.deleteIfExists(Paths.get(UPLOAD_DIR + movie.getPosterFileName()));
            }
            movieService.deleteMovie(id);
            return ResponseEntity.noContent().build();
        } catch (IOException e) {
            throw new BusinessException("Failed to delete poster: " + e.getMessage(), "POSTER_DELETE_ERROR");
        }
    }

    @GetMapping("/poster/{filename}")
    public ResponseEntity<byte[]> getPosterImage(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(UPLOAD_DIR + filename);
            if (!Files.exists(filePath)) {
                throw new BusinessException("Poster not found: " + filename, "POSTER_NOT_FOUND");
            }

            byte[] image = Files.readAllBytes(filePath);
            String contentType = Files.probeContentType(filePath);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(image);
        } catch (IOException e) {
            throw new BusinessException("Failed to read poster: " + e.getMessage(), "POSTER_READ_ERROR");
        }
    }

    private String generateUniqueFileName(String originalFilename) {
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new BusinessException("Invalid file name", "INVALID_FILENAME");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        return UUID.randomUUID().toString() + extension;
    }
}