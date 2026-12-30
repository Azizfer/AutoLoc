package tn.esprit.tpautoloc.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.tpautoloc.domain.Reservation;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.repository.IReservationRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class VehiculeReleaseScheduler {

    private final IVehiculeRepository vehiculeRepository;
    private final IReservationRepository reservationRepository;

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void libererVehicules() {

        LocalDate aujourdhui = LocalDate.now();

        List<Vehicule> vehicules =
                vehiculeRepository.trouverVehiculesAReleaser(aujourdhui);

        int nombreLiberes = 0;

        for (Vehicule vehicule : vehicules) {

            List<Reservation> reservations =
                    reservationRepository
                            .findByVehicule_IdVehiculeAndStatutNot(
                                    vehicule.getIdVehicule(),
                                    StatutReservation.ANNULEE);

            // 1. Clôturer les réservations expirées
            for (Reservation r : reservations) {

                if (r.getStatut() == StatutReservation.CONFIRMEE
                        && r.getDateFin().isBefore(aujourdhui)) {

                    r.setStatut(StatutReservation.TERMINEE);
                    reservationRepository.save(r);
                }
            }

            // 2. Vérifier les autres réservations actives
            boolean reservationActive = reservations.stream()
                    .anyMatch(r ->
                            r.getStatut() == StatutReservation.CONFIRMEE
                                    && !r.getDateDebut().isAfter(aujourdhui)
                                    && !r.getDateFin().isBefore(aujourdhui));

            // 3. Libérer uniquement si aucune réservation active
            if (!reservationActive) {

                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(vehicule);

                nombreLiberes++;

                log.info("[SCHEDULER] Vehicule {} libere",
                        vehicule.getImmatriculation());

            } else {

                log.info("[SCHEDULER] Vehicule {} non libere : "
                                + "reservation active",
                        vehicule.getImmatriculation());
            }
        }

        log.info("[SCHEDULER] {} vehicule(s) libere(s)",
                nombreLiberes);
    }
}