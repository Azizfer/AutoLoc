
package tn.esprit.tpautoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.service.IReservationService;
import tn.esprit.tpautoloc.web.dto.ReservationRequestDTO;
import tn.esprit.tpautoloc.web.dto.ReservationResponseDTO;
import tn.esprit.tpautoloc.web.validator.ReservationRequestValidator;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import tn.esprit.tpautoloc.web.dto.TopClientDTO;
import tn.esprit.tpautoloc.service.IContratService;
import tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IContratService contratService;
    private final IReservationService reservationService;
    private final ReservationRequestValidator reservationRequestValidator;

    @PostMapping
    public ResponseEntity<?> create(
            @Valid @RequestBody ReservationRequestDTO dto,
            BindingResult result) {

        reservationRequestValidator.validate(dto, result);

        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(
                    result.getFieldErrors()
                            .stream()
                            .map(error -> error.getField()
                                    + " : "
                                    + error.getDefaultMessage())
                            .toList());
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.create(dto));
    }


    @GetMapping("/chiffre-affaires-agences")
    public ResponseEntity<List<ChiffreAffaireAgenceDTO>> chiffreAffaireParAgence() {

        return ResponseEntity.ok(
                contratService.chiffreAffaireParAgence());
    }


    @GetMapping
    public ResponseEntity<List<ReservationResponseDTO>> findAll() {
        return ResponseEntity.ok(reservationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponseDTO> findById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reservationService.findById(id));
    }


    @GetMapping("/top-clients")
    public ResponseEntity<List<TopClientDTO>> topClients(
            @RequestParam(defaultValue = "5") int limit) {

        return ResponseEntity.ok(
                reservationService.topClients(
                        PageRequest.of(0, limit)));
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequestDTO dto,
            BindingResult result) {

        reservationRequestValidator.validate(dto, result);

        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(
                    result.getFieldErrors()
                            .stream()
                            .map(error -> error.getField()
                                    + " : "
                                    + error.getDefaultMessage())
                            .toList());
        }

        return ResponseEntity.ok(
                reservationService.update(id, dto));
    }


    @GetMapping("/periode")
    public ResponseEntity<List<ReservationResponseDTO>> findByDateDebutBetween(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate debut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin) {

        return ResponseEntity.ok(
                reservationService.findByDateDebutBetween(debut, fin));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(
            @PathVariable Long id) {

        reservationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> count() {
        return ResponseEntity.ok(reservationService.count());
    }

    @PutMapping("/{id}/annuler")
    public ResponseEntity<Void> annulerReservation(
            @PathVariable Long id) {

        reservationService.annulerReservation(id);
        return ResponseEntity.noContent().build();
    }

    // Atelier 8
    @GetMapping("/statut")
    public ResponseEntity<List<ReservationResponseDTO>> findByStatut(
            @RequestParam StatutReservation statut) {

        return ResponseEntity.ok(
                reservationService.findByStatut(statut));
    }
}
