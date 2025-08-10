package fr.rocamora.barrali.gestioncinema.controllers;

import fr.rocamora.barrali.gestioncinema.dtos.MovieDto;
import fr.rocamora.barrali.gestioncinema.dtos.SessionDto;
import fr.rocamora.barrali.gestioncinema.dtos.SessionRequestDto;
import fr.rocamora.barrali.gestioncinema.services.IHallService;
import fr.rocamora.barrali.gestioncinema.services.IMovieService;
import fr.rocamora.barrali.gestioncinema.services.ISessionService;
import fr.rocamora.barrali.gestioncinema.utils.TimeUtils;
import fr.rocamora.barrali.gestioncinema.exceptionHandler.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@CrossOrigin(origins = "*")
public class SessionController {

    private final ISessionService sessionService;
    private final IMovieService movieService;
    private final IHallService hallService;
    private static final int CLEANING_TIME_MINUTES = 30;
    private static final String DATE_FORMAT = "dd-MM-yyyy-HH:mm";

    @Autowired
    public SessionController(ISessionService sessionService,
                             IMovieService movieService,
                             IHallService hallService) {
        this.sessionService = sessionService;
        this.movieService = movieService;
        this.hallService = hallService;
    }

    @GetMapping
    public ResponseEntity<List<SessionDto>> getAllSessions() {
        return ResponseEntity.ok(sessionService.getAllSessions());
    }

    @GetMapping("/{movieId}/{hallId}/{dateStr}")
    public ResponseEntity<SessionDto> getSession(
            @PathVariable Long movieId,
            @PathVariable Long hallId,
            @PathVariable String dateStr) {
        try {
            SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT);
            Date date = formatter.parse(dateStr);
            return ResponseEntity.ok(sessionService.getSessionById(movieId, hallId, date));
        } catch (ParseException e) {
            throw new BusinessException("Invalid date format. Required format: " + DATE_FORMAT, "INVALID_DATE_FORMAT");
        }
    }

    @PostMapping
    public ResponseEntity<SessionDto> createSession(@RequestBody SessionRequestDto requestDto) {
        try {
            SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT);
            Date date = formatter.parse(requestDto.getDateStr());

            SessionDto sessionDto = SessionDto.builder()
                    .movieId(requestDto.getMovieId())
                    .hallId(requestDto.getHallId())
                    .date(date)
                    .build();

            validateSessionTiming(sessionDto);
            return ResponseEntity.ok(sessionService.saveSession(sessionDto));
        } catch (ParseException e) {
            throw new BusinessException("Invalid date format. Required format: " + DATE_FORMAT, "INVALID_DATE_FORMAT");
        }
    }

    @PutMapping("/{movieId}/{hallId}/{dateStr}")
    public ResponseEntity<SessionDto> updateSession(
            @PathVariable Long movieId,
            @PathVariable Long hallId,
            @PathVariable String dateStr,
            @RequestBody SessionRequestDto requestDto) {
        try {
            SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT);
            Date oldDate = formatter.parse(dateStr);
            Date newDate = formatter.parse(requestDto.getDateStr());

            SessionDto sessionDto = SessionDto.builder()
                    .movieId(requestDto.getMovieId())
                    .hallId(requestDto.getHallId())
                    .date(newDate)
                    .build();

            validateSessionTiming(sessionDto);
            return ResponseEntity.ok(sessionService.updateSession(movieId, hallId, oldDate, sessionDto));
        } catch (ParseException e) {
            throw new BusinessException("Invalid date format. Required format: " + DATE_FORMAT, "INVALID_DATE_FORMAT");
        }
    }

    @DeleteMapping("/{movieId}/{hallId}/{dateStr}")
    public ResponseEntity<Void> deleteSession(
            @PathVariable Long movieId,
            @PathVariable Long hallId,
            @PathVariable String dateStr) {
        try {
            SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT);
            Date date = formatter.parse(dateStr);
            sessionService.deleteSession(movieId, hallId, date);
            return ResponseEntity.noContent().build();
        } catch (ParseException e) {
            throw new BusinessException("Invalid date format. Required format: " + DATE_FORMAT, "INVALID_DATE_FORMAT");
        }
    }

    private void validateSessionTiming(SessionDto sessionDto) {
        // Validate that the session is not in the past
        Date now = new Date();
        if (sessionDto.getDate().before(now)) {
            throw new BusinessException("Cannot schedule sessions in the past", "INVALID_SESSION_DATE");
        }

        // Get movie duration
        MovieDto movie = movieService.getMovieById(sessionDto.getMovieId());
        int movieDurationMinutes = TimeUtils.parseMovieDuration(movie.getDuration());

        // Calculate session end time including cleaning time
        Date sessionEndTime = TimeUtils.addMinutesToDate(sessionDto.getDate(),
                movieDurationMinutes + CLEANING_TIME_MINUTES);

        // Get all sessions for the same hall on the same day
        List<SessionDto> hallSessions = sessionService.getSessionsByHallAndDate(
                sessionDto.getHallId(),
                sessionDto.getDate()
        );

        // Check for overlapping sessions
        for (SessionDto existingSession : hallSessions) {
            // Skip the current session (for updates)
            if (existingSession.getMovieId().equals(sessionDto.getMovieId()) &&
                    existingSession.getHallId().equals(sessionDto.getHallId()) &&
                    existingSession.getDate().equals(sessionDto.getDate())) {
                continue;
            }

            MovieDto existingMovie = movieService.getMovieById(existingSession.getMovieId());
            int existingMovieDuration = TimeUtils.parseMovieDuration(existingMovie.getDuration());
            Date existingSessionEndTime = TimeUtils.addMinutesToDate(existingSession.getDate(),
                    existingMovieDuration + CLEANING_TIME_MINUTES);

            // Check if sessions overlap
            if (!(sessionDto.getDate().after(existingSessionEndTime) ||
                    sessionEndTime.before(existingSession.getDate()))) {
                throw new BusinessException(
                        "Session overlaps with existing session in the same hall",
                        "SESSION_OVERLAP"
                );
            }
        }
    }
}