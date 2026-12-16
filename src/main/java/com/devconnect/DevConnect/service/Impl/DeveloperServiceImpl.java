package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer =  developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", developerId
                ));

        return DeveloperResponseDTO.from(developer);
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {

        List<Developer> developers = developerRepository.getDeveloperBySkill(skill);
        if(developers == null || developers.isEmpty()) {
            return List.of();
        }

        return developers.stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());

    }

    @Override
    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO createDeveloperRequestDTO
    ) {

        if(developerRepository.existsByEmailOrPhoneNumber(
                createDeveloperRequestDTO.getEmail(), createDeveloperRequestDTO.getPhoneNumber())) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(createDeveloperRequestDTO.getName());
        newDeveloper.setEmail(createDeveloperRequestDTO.getEmail());
        newDeveloper.setPhoneNumber(createDeveloperRequestDTO.getPhoneNumber());
        newDeveloper.setBio(createDeveloperRequestDTO.getBio());
        newDeveloper.setLinkedInURL(createDeveloperRequestDTO.getLinkedInUrl());
        newDeveloper.setGitHubURL(createDeveloperRequestDTO.getGithubUrl());
        newDeveloper.setYearsOfExperience(createDeveloperRequestDTO.getYearsOfExperience());
        newDeveloper.addSkills(skillResolver.resolve(createDeveloperRequestDTO.getSkills()));



        Developer savedDeveloper = developerRepository.save(newDeveloper);

        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(
            Long developerId,
            UpdateDeveloperRequestDTO updateDeveloperRequestDTO) {

        Optional<Developer> existing = developerRepository.findById(developerId);
        if(existing.isEmpty()) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }

        Developer developer = existing.get();

        // unique email/phone, but ignore this developer's own row
        if(developerRepository.existsByEmailAndDeveloperIdNot(
                updateDeveloperRequestDTO.getEmail(), developerId)
                || developerRepository.existsByPhoneNumberAndDeveloperIdNot(
                updateDeveloperRequestDTO.getPhoneNumber(), developerId)) {
            return null;
        }

        developer.setName(updateDeveloperRequestDTO.getName());
        developer.setEmail(updateDeveloperRequestDTO.getEmail());
        developer.setPhoneNumber(updateDeveloperRequestDTO.getPhoneNumber());
        developer.setBio(updateDeveloperRequestDTO.getBio());
        developer.setLinkedInURL(updateDeveloperRequestDTO.getLinkedInUrl());
        developer.setGitHubURL(updateDeveloperRequestDTO.getGithubUrl());
        developer.setYearsOfExperience(updateDeveloperRequestDTO.getYearsOfExperience());
        replaceSkills(developer, skillResolver.resolve(updateDeveloperRequestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.save(developer);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(
            Long developerId,
            PatchDeveloperRequestDTO patchDeveloperRequestDTO) {

        Optional<Developer> existing = developerRepository.findById(developerId);
        if(existing.isEmpty()) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }

        Developer developer = existing.get();

        // only touch fields that were actually in the JSON
        if(patchDeveloperRequestDTO.isNamePresent()) {
            if(patchDeveloperRequestDTO.getName() == null || patchDeveloperRequestDTO.getName().isBlank()) {
                throw new IllegalArgumentException("name cannot be null or blank");
            }
            developer.setName(patchDeveloperRequestDTO.getName());
        }

        if(patchDeveloperRequestDTO.isEmailPresent()) {
            if(patchDeveloperRequestDTO.getEmail() == null || patchDeveloperRequestDTO.getEmail().isBlank()) {
                throw new IllegalArgumentException("email cannot be null or blank");
            }
            if(developerRepository.existsByEmailAndDeveloperIdNot(
                    patchDeveloperRequestDTO.getEmail(), developerId)) {
                return null;
            }
            developer.setEmail(patchDeveloperRequestDTO.getEmail());
        }

        if(patchDeveloperRequestDTO.isPhoneNumberPresent()) {
            if(patchDeveloperRequestDTO.getPhoneNumber() == null || patchDeveloperRequestDTO.getPhoneNumber().isBlank()) {
                throw new IllegalArgumentException("phoneNumber cannot be null or blank");
            }
            if(developerRepository.existsByPhoneNumberAndDeveloperIdNot(
                    patchDeveloperRequestDTO.getPhoneNumber(), developerId)) {
                return null;
            }
            developer.setPhoneNumber(patchDeveloperRequestDTO.getPhoneNumber());
        }

        if(patchDeveloperRequestDTO.isBioPresent()) {
            if(patchDeveloperRequestDTO.getBio() == null || patchDeveloperRequestDTO.getBio().isBlank()) {
                throw new IllegalArgumentException("bio cannot be null or blank");
            }
            developer.setBio(patchDeveloperRequestDTO.getBio());
        }

        // explicit null is allowed here — it clears the URL
        if(patchDeveloperRequestDTO.isGithubUrlPresent()) {
            developer.setGitHubURL(patchDeveloperRequestDTO.getGithubUrl());
        }

        if(patchDeveloperRequestDTO.isLinkedInUrlPresent()) {
            developer.setLinkedInURL(patchDeveloperRequestDTO.getLinkedInUrl());
        }

        if(patchDeveloperRequestDTO.isYearsOfExperiencePresent()) {
            if(patchDeveloperRequestDTO.getYearsOfExperience() == null) {
                throw new IllegalArgumentException("yearsOfExperience cannot be null");
            }
            developer.setYearsOfExperience(patchDeveloperRequestDTO.getYearsOfExperience());
        }

        if(patchDeveloperRequestDTO.isSkillsPresent()) {
            if(patchDeveloperRequestDTO.getSkills() == null) {
                throw new IllegalArgumentException("skills cannot be null. Omit the field or send an empty list");
            }
            replaceSkills(developer, skillResolver.resolve(patchDeveloperRequestDTO.getSkills()));
        }

        Developer savedDeveloper = developerRepository.save(developer);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    private void replaceSkills(Developer developer, List<Skill> skills) {
        if(developer.getSkills() == null) {
            developer.addSkills(skills);
            return;
        }
        developer.getSkills().clear();
        developer.getSkills().addAll(skills);
    }

}
