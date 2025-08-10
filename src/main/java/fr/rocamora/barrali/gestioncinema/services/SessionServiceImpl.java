package fr.rocamora.barrali.gestioncinema.services;

import fr.rocamora.barrali.gestioncinema.dtos.SessionDto;
import fr.rocamora.barrali.gestioncinema.entities.Session;
import fr.rocamora.barrali.gestioncinema.entities.Movie;
import fr.rocamora.barrali.gestioncinema.entities.Hall;
import fr.rocamora.barrali.gestioncinema.mappers.SessionMapper;
import fr.rocamora.barrali.gestioncinema.repositories.SessionRepository;
import fr.rocamora.barrali.gestioncinema.repositories.MovieRepository;
import fr.rocamora.barrali.gestioncinema.repositories.HallRepository;
import fr.rocamora.barrali.gestioncinema.exceptionHandler.ResourceNotFoundException;
import fr.rocamora.barrali.gestioncinema.exceptionHandler.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.List;
import java.util.Date;
import java.util.stream.Collectors;

@Service
public class SessionServiceImpl implements ISessionService {

    private final SessionRepository sessionRepository;
    private final MovieRepository movieRepository;
    private final HallRepository hallRepository;

    @Autowired
    public SessionServiceImpl(
            SessionRepository sessionRepository,
            MovieRepository movieRepository,
            HallRepository hallRepository) {
        this.sessionRepository = sessionRepository;
        this.movieRepository = movieRepository;
        this.hallRepository = hallRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionDto> getAllSessions() {
        List<Session> sessions = sessionRepository.findAll();
        if (sessions.isEmpty()) {
            throw new ResourceNotFoundException("No sessions found in the database");
        }
        return SessionMapper.toDtos(sessions);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionDto getSessionById(Long movieId, Long hallId, Date date) {
        Movie movie = getMovieById(movieId);
        Hall hall = getHallById(hallId);

        Session.SessionId sessionId = new Session.SessionId(movie, hall, date);
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        return SessionMapper.toDto(session);
    }

    @Override
    @Transactional
    public SessionDto saveSession(SessionDto sessionDto) {
        validateSessionData(sessionDto);

        Movie movie = getMovieById(sessionDto.getMovieId());
        Hall hall = getHallById(sessionDto.getHallId());

        Session session = new Session(movie, hall, sessionDto.getDate());

        Session savedSession = sessionRepository.save(session);
        return SessionMapper.toDto(savedSession);
    }

    @Override
    @Transactional
    public void deleteSession(Long movieId, Long hallId, Date date) {
        Movie movie = getMovieById(movieId);
        Hall hall = getHallById(hallId);

        Session.SessionId sessionId = new Session.SessionId(movie, hall, date);

        if (!sessionRepository.existsById(sessionId)) {
            throw new ResourceNotFoundException("Session not found");
        }

        sessionRepository.deleteById(sessionId);
    }

    @Override
    @Transactional
    public SessionDto updateSession(Long movieId, Long hallId, Date date, SessionDto sessionDto) {
        validateSessionData(sessionDto);

        // Find existing session
        Movie currentMovie = getMovieById(movieId);
        Hall currentHall = getHallById(hallId);
        Session.SessionId currentId = new Session.SessionId(currentMovie, currentHall, date);

        sessionRepository.findById(currentId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        // Create new session with updated data
        Movie newMovie = getMovieById(sessionDto.getMovieId());
        Hall newHall = getHallById(sessionDto.getHallId());

        // Delete old session and create new one (as we can't update the ID)
        sessionRepository.deleteById(currentId);

        Session newSession = new Session(newMovie, newHall, sessionDto.getDate());
        Session savedSession = sessionRepository.save(newSession);

        return SessionMapper.toDto(savedSession);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionDto> getSessionsByHallAndDate(Long hallId, Date date) {
        Hall hall = getHallById(hallId);

        // Get start and end of the given date
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();

        calendar.add(Calendar.DAY_OF_MONTH, 1);
        Date endDate = calendar.getTime();

        // Filter sessions for the given hall and date
        List<Session> sessions = hall.getSessions().stream()
                .filter(session -> {
                    Date sessionDate = session.getDate();
                    return !sessionDate.before(startDate) && sessionDate.before(endDate);
                })
                .collect(Collectors.toList());

        return SessionMapper.toDtos(sessions);
    }

    private Movie getMovieById(Long movieId) {
        return movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
    }

    private Hall getHallById(Long hallId) {
        return hallRepository.findById(hallId)
                .orElseThrow(() -> new ResourceNotFoundException("Hall not found with id: " + hallId));
    }

    private void validateSessionData(SessionDto sessionDto) {
        if (sessionDto == null) {
            throw new BusinessException("Session data cannot be null", "INVALID_SESSION");
        }
        if (sessionDto.getDate() == null) {
            throw new BusinessException("Session date cannot be null", "INVALID_DATE");
        }
        if (sessionDto.getMovieId() == null) {
            throw new BusinessException("Movie ID cannot be null", "INVALID_MOVIE");
        }
        if (sessionDto.getHallId() == null) {
            throw new BusinessException("Hall ID cannot be null", "INVALID_HALL");
        }

        // Additional validations are handled in the controller
    }
}