
package tn.esprit.tpautoloc.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.web.dto.VehiculeDTO;
import java.time.LocalDate;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;

public interface IVehiculeService {

    long testerPerformanceAOP();

    VehiculeDTO create(VehiculeDTO dto);

    VehiculeDTO findById(Long id);

    List<VehiculeDTO> findAll();

    VehiculeDTO update(Long id, VehiculeDTO dto);

    void deleteById(Long id);

    long count();

    void affecterVehiculeAAgence(Long vehiculeId, Long agenceId);

    void desaffecterVehiculeDeAgence(Long vehiculeId);

    // Atelier 8 - Query Methods

    List<VehiculeDTO> findByAgenceVille(String ville);

    Page<VehiculeDTO> findByStatut(
            StatutVehicule statut, Pageable pageable);

    // JPQL
    List<VehiculeDTO> rechercherVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin);

    List<VehiculeDTO> trouverVehiculesAReleaser(LocalDate aujourdhui);

    List<VehiculeDTO> findAllByOrderByTarifJournalierAsc();

    boolean existsByIdVehiculeAndStatut(
            Long vehiculeId, StatutVehicule statut);

    long countByStatut(StatutVehicule statut);


}
