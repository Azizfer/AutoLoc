
package tn.esprit.tpautoloc.service;

import java.util.List;

import tn.esprit.tpautoloc.web.dto.ContratDTO;
import tn.esprit.tpautoloc.web.dto.ContratCreationDTO;
import tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO;
import java.time.LocalDate;
public interface IContratService {

    ContratDTO create(ContratCreationDTO dto);

    ContratDTO findById(Long id);

    List<ContratDTO> findAll();

    ContratDTO update(Long id, ContratDTO dto);

    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();

    List<ContratDTO> trouverContratsAEcheanceProche(
            LocalDate aujourdhui,
            LocalDate dateLimite);
    
    void deleteById(Long id);

    long count();
}
