
package tn.esprit.tpautoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.tpautoloc.domain.Agence;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.repository.IAgenceRepository;
import tn.esprit.tpautoloc.service.IAgenceService;
import tn.esprit.tpautoloc.web.dto.AgenceDTO;
import tn.esprit.tpautoloc.web.mapper.AgenceMapper;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class AgenceServiceImpl implements IAgenceService {

    private static final String AGENCE = "Agence";

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    public AgenceDTO create(AgenceDTO dto) {

        if (dto.getId() != null) {
            throw new IllegalArgumentException(
                    "Une nouvelle agence ne doit pas avoir d'identifiant");
        }

        Agence agence = agenceMapper.toEntity(dto);

        verifierAgence(agence);

        return agenceMapper.toDto(
                agenceRepository.save(agence));
    }

    @Override
    public AgenceDTO findById(Long id) {

        Agence agence = agenceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(AGENCE, id));

        return agenceMapper.toDto(agence);
    }

    @Override
    public void testerExceptionAOP() {
        throw new IllegalStateException(
                "Exception volontaire pour tester ExceptionHandlingAspect"
        );
    }

    @Override
    public List<AgenceDTO> findAll() {

        return agenceRepository.findAll()
                .stream()
                .map(agenceMapper::toDto)
                .toList();
    }

    @Override
    public AgenceDTO update(Long id, AgenceDTO dto) {

        Agence agence = agenceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(AGENCE, id));

        agence.setNom(dto.getNom());
        agence.setVille(dto.getVille());
        agence.setAdresse(dto.getAdresse());
        agence.setTelephone(dto.getTelephone());

        verifierAgence(agence);

        return agenceMapper.toDto(
                agenceRepository.save(agence));
    }

    @Override
    public void deleteById(Long id) {

        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException(AGENCE, id);
        }

        agenceRepository.deleteById(id);
    }

    @Override
    public long count() {
        return agenceRepository.count();
    }

    @Override
    public boolean existsById(Long id) {
        return agenceRepository.existsById(id);
    }

    private void verifierAgence(Agence agence) {

        if (agence.getNom() == null || agence.getNom().isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom de l'agence est obligatoire");
        }

        if (agence.getVille() == null || agence.getVille().isBlank()) {
            throw new IllegalArgumentException(
                    "La ville de l'agence est obligatoire");
        }
    }

    // Atelier 8
    @Override
    public Optional<AgenceDTO> findByVille(String ville) {

        return agenceRepository.findByVille(ville)
                .map(agenceMapper::toDto);
    }
}
