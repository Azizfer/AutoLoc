
package tn.esprit.tpautoloc.service;

import java.time.LocalDate;
import java.util.List;

import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.web.dto.ReservationRequestDTO;
import tn.esprit.tpautoloc.web.dto.ReservationResponseDTO;
import org.springframework.data.domain.Pageable;
import tn.esprit.tpautoloc.web.dto.TopClientDTO;

public interface IReservationService {

    ReservationResponseDTO create(ReservationRequestDTO dto);

    ReservationResponseDTO findById(Long id);

    List<ReservationResponseDTO> findAll();

    ReservationResponseDTO update(
            Long id, ReservationRequestDTO dto);

    void deleteById(Long id);

    long count();

    void annulerReservation(Long id);

    // Atelier 8
    List<ReservationResponseDTO> findByStatut(
            StatutReservation statut);

    List<TopClientDTO> topClients(Pageable pageable);

    List<ReservationResponseDTO> findByDateDebutBetween(
            LocalDate debut, LocalDate fin);
}
