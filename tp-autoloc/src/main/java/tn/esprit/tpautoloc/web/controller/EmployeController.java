
package tn.esprit.tpautoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.esprit.tpautoloc.service.IEmployeService;
import tn.esprit.tpautoloc.web.dto.EmployeDTO;

import java.util.List;

@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
public class EmployeController {

    private final IEmployeService employeService;

    @PostMapping
    public ResponseEntity<EmployeDTO> create(
            @Valid @RequestBody EmployeDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeService.create(dto));
    }

    @GetMapping
    public ResponseEntity<List<EmployeDTO>> findAll() {
        return ResponseEntity.ok(employeService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeDTO> findById(
            @PathVariable Long id) {

        return ResponseEntity.ok(employeService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody EmployeDTO dto) {

        return ResponseEntity.ok(employeService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(
            @PathVariable Long id) {

        employeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> count() {
        return ResponseEntity.ok(employeService.count());
    }

    @PutMapping("/{employeId}/affecter/{agenceId}")
    public ResponseEntity<Void> affecter(
            @PathVariable Long employeId,
            @PathVariable Long agenceId) {

        employeService.affecterEmployeAAgence(employeId, agenceId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{employeId}/desaffecter")
    public ResponseEntity<Void> desaffecter(
            @PathVariable Long employeId) {

        employeService.desaffecterEmployeDeAgence(employeId);
        return ResponseEntity.noContent().build();
    }

    // Atelier 8
    @GetMapping("/agence")
    public ResponseEntity<List<EmployeDTO>> findByAgenceNom(
            @RequestParam String nomAgence) {

        return ResponseEntity.ok(
                employeService.findByAgenceNom(nomAgence));
    }
}
