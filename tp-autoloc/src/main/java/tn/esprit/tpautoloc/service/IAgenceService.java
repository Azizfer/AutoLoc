
package tn.esprit.tpautoloc.service;

import tn.esprit.tpautoloc.web.dto.AgenceDTO;

import java.util.List;
import java.util.Optional;

public interface IAgenceService {

    void testerExceptionAOP();

    AgenceDTO create(AgenceDTO dto);

    AgenceDTO findById(Long id);

    List<AgenceDTO> findAll();

    AgenceDTO update(Long id, AgenceDTO dto);

    void deleteById(Long id);

    long count();

    boolean existsById(Long id);

    // Atelier 8
    Optional<AgenceDTO> findByVille(String ville);
}
