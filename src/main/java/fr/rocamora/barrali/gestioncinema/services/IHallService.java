package fr.rocamora.barrali.gestioncinema.services;

import fr.rocamora.barrali.gestioncinema.dtos.HallDto;
import fr.rocamora.barrali.gestioncinema.entities.Hall;

import java.util.List;

public interface IHallService {
    //CRUD
    List<HallDto> getAllHalls();
    HallDto getHallById(Long id);
    HallDto saveHall(HallDto hallDto);  // Changed from Hall to HallDto
    void deleteHall(Long id);
    HallDto updateHall(Long id, HallDto hallDto);
}
