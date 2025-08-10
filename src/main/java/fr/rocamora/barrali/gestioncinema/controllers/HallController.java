package fr.rocamora.barrali.gestioncinema.controllers;

import fr.rocamora.barrali.gestioncinema.dtos.HallDto;
import fr.rocamora.barrali.gestioncinema.services.IHallService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/halls")
@CrossOrigin(origins = "*")
public class HallController {

    private final IHallService hallService;

    @Autowired
    public HallController(IHallService hallService) {
        this.hallService = hallService;
    }

    @GetMapping
    public ResponseEntity<List<HallDto>> getAllHalls() {
        return ResponseEntity.ok(hallService.getAllHalls());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HallDto> getHallById(@PathVariable Long id) {
        return ResponseEntity.ok(hallService.getHallById(id));
    }

    @PostMapping
    public ResponseEntity<HallDto> createHall(@RequestBody HallDto hallDto) {
        return ResponseEntity.ok(hallService.saveHall(hallDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<HallDto> updateHall(
            @PathVariable Long id,
            @RequestBody HallDto hallDto) {
        return ResponseEntity.ok(hallService.updateHall(id, hallDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHall(@PathVariable Long id) {
        hallService.deleteHall(id);
        return ResponseEntity.noContent().build();
    }
}