package fr.rocamora.barrali.gestioncinema.services;

import fr.rocamora.barrali.gestioncinema.dtos.HallDto;
import fr.rocamora.barrali.gestioncinema.entities.Hall;
import fr.rocamora.barrali.gestioncinema.mappers.HallMapper;
import fr.rocamora.barrali.gestioncinema.repositories.HallRepository;
import fr.rocamora.barrali.gestioncinema.repositories.SessionRepository;
import fr.rocamora.barrali.gestioncinema.exceptionHandler.ResourceNotFoundException;
import fr.rocamora.barrali.gestioncinema.exceptionHandler.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HallServiceImpl implements IHallService {

    private final HallRepository hallRepository;
    private final SessionRepository sessionRepository;

    @Autowired
    public HallServiceImpl(HallRepository hallRepository, SessionRepository sessionRepository) {
        this.hallRepository = hallRepository;
        this.sessionRepository = sessionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HallDto> getAllHalls() {
        List<Hall> halls = hallRepository.findAll();
        if (halls.isEmpty()) {
            throw new ResourceNotFoundException("No halls found in the database");
        }
        return HallMapper.toDtos(halls);
    }

    @Override
    @Transactional(readOnly = true)
    public HallDto getHallById(Long id) {
        Hall hall = hallRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hall not found with id: " + id));
        return HallMapper.toDto(hall);
    }

    @Override
    @Transactional
    public HallDto saveHall(HallDto hallDto) {
        validateHallData(hallDto);
        Hall hall = HallMapper.toEntity(hallDto);
        return HallMapper.toDto(hallRepository.save(hall));
    }

    @Override
    @Transactional
    public void deleteHall(Long id) {
        Hall hall = hallRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hall not found with id: " + id));

        // Vérifier si la salle est utilisée dans des sessions
        if (!hall.getSessions().isEmpty()) {
            throw new BusinessException("Cannot delete hall with id: " + id + " as it is associated with existing sessions", "401");
        }

        hallRepository.deleteById(id);
    }

    @Override
    @Transactional
    public HallDto updateHall(Long id, HallDto hallDto) {
        validateHallData(hallDto);

        Hall existingHall = hallRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hall not found with id: " + id));

        Hall hallData = HallMapper.toEntity(hallDto);

        updateHallFields(existingHall, hallData);

        return HallMapper.toDto(hallRepository.save(existingHall));
    }

    private void validateHallData(HallDto hallDto) {
        if (hallDto == null) {
            throw new BusinessException("Hall data cannot be null","404");
        }
        if (hallDto.getName() == null || hallDto.getName().trim().isEmpty()) {
            throw new BusinessException("Hall name cannot be empty", "404");
        }
    }

    private void updateHallFields(Hall existingHall, Hall hallData) {
        existingHall.setName(hallData.getName());
    }
}