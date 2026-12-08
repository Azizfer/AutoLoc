
package tn.esprit.tpautoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.tpautoloc.domain.Client;
import tn.esprit.tpautoloc.domain.Reservation;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.observer.ReservationSubject;
import tn.esprit.tpautoloc.repository.IClientRepository;
import tn.esprit.tpautoloc.repository.IReservationRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;
import tn.esprit.tpautoloc.service.IReservationService;
import tn.esprit.tpautoloc.service.factory.TarificationStrategyFactory;
import tn.esprit.tpautoloc.service.strategy.ITarificationStrategy;
import tn.esprit.tpautoloc.web.dto.ReservationRequestDTO;
import tn.esprit.tpautoloc.web.dto.ReservationResponseDTO;
import tn.esprit.tpautoloc.web.mapper.ReservationMapper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.data.domain.Pageable;
import tn.esprit.tpautoloc.web.dto.TopClientDTO;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements IReservationService {

    private static final String RESERVATION = "Reservation";
    private static final String CLIENT = "Client";
    private static final String VEHICULE = "Vehicule";

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final ReservationMapper reservationMapper;
    private final ReservationSubject reservationSubject;
    private final TarificationStrategyFactory tarificationStrategyFactory;

    @Override
    public ReservationResponseDTO create(ReservationRequestDTO dto) {

        verifierDates(dto);

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                CLIENT, dto.getClientId()));

        Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                VEHICULE, dto.getVehiculeId()));

        Reservation reservation = new Reservation();

        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());
        reservation.setStatut(StatutReservation.EN_ATTENTE);

        Reservation saved = reservationRepository.save(reservation);

        return convertirEnDTO(saved);
    }


    @Override
    public List<TopClientDTO> topClients(Pageable pageable) {
        return reservationRepository.topClients(pageable);
    }


    @Override
    public List<ReservationResponseDTO> findByDateDebutBetween(
            LocalDate debut, LocalDate fin) {

        return reservationRepository
                .findByDateDebutBetween(debut, fin)
                .stream()
                .map(this::convertirEnDTO)
                .toList();
    }



    @Override
    public ReservationResponseDTO findById(Long id) {

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(RESERVATION, id));

        return convertirEnDTO(reservation);
    }

    @Override
    public List<ReservationResponseDTO> findAll() {

        return reservationRepository.findAll()
                .stream()
                .map(this::convertirEnDTO)
                .toList();
    }

    @Override
    public ReservationResponseDTO update(
            Long id, ReservationRequestDTO dto) {

        verifierDates(dto);

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(RESERVATION, id));

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                CLIENT, dto.getClientId()));

        Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                VEHICULE, dto.getVehiculeId()));

        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());

        return convertirEnDTO(
                reservationRepository.save(reservation));
    }

    @Override
    public void deleteById(Long id) {

        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException(RESERVATION, id);
        }

        reservationRepository.deleteById(id);
    }

    @Override
    public long count() {
        return reservationRepository.count();
    }

    @Override
    public void annulerReservation(Long id) {

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(RESERVATION, id));

        reservation.setStatut(StatutReservation.ANNULEE);

        reservationRepository.save(reservation);

        reservationSubject.notifierAnnulation(reservation);
    }

    private void verifierDates(ReservationRequestDTO dto) {

        if (dto.getDateDebut() == null || dto.getDateFin() == null) {
            throw new IllegalArgumentException(
                    "Les dates sont obligatoires");
        }

        if (dto.getDateDebut().isBefore(
                LocalDate.now(ZoneId.of("Africa/Tunis")))) {

            throw new IllegalArgumentException(
                    "La date de début ne doit pas être passée");
        }

        if (!dto.getDateFin().isAfter(dto.getDateDebut())) {

            throw new IllegalArgumentException(
                    "La date de fin doit être postérieure à la date de début");
        }
    }

    private ReservationResponseDTO convertirEnDTO(
            Reservation reservation) {

        ReservationResponseDTO dto =
                reservationMapper.toDto(reservation);

        ITarificationStrategy strategie =
                tarificationStrategyFactory.resoudre(reservation);

        dto.setTarifEstime(
                strategie.calculerTarif(
                        reservation.getVehicule(),
                        reservation));

        return dto;
    }
 
    @Override
    public List<ReservationResponseDTO> findByStatut(
            StatutReservation statut) {

        return reservationRepository.findByStatut(statut)
                .stream()
                .map(this::convertirEnDTO)
                .toList();
    }
}
