package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = projectRepository.findById(id).orElse(null);

        if(project == null) {
            throw new ResourceNotFoundException("Project", "id", id);
        }

        return ProjectResponseDTO.from(project);
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        List<Project> projects = projectRepository.getProjectsBySkill(skill);
        if(projects == null || projects.isEmpty()) {
            return List.of();
        }

        return projects.stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if(!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer", "id", id);
        }

        List<Project> projects = projectRepository.getProjectsByDeveloperId(id);
        if(projects == null || projects.isEmpty()) {
            return List.of();
        }

        return projects.stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO) {
        Developer owner = developerRepository.findById(createProjectRequestDTO.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", createProjectRequestDTO.getOwnerId()
                ));

        Project project = new Project();
        project.setProjectTitle(createProjectRequestDTO.getProjectTitle());
        project.setDescription(createProjectRequestDTO.getDescription());
        project.setGithubUrl(createProjectRequestDTO.getGithubUrl());
        project.setOwner(owner);
        replaceTechStack(project, skillResolver.resolve(createProjectRequestDTO.getTechStack()));
        replaceMembers(project, owner, createProjectRequestDTO.getMemberIds());

        Project savedProject = projectRepository.save(project);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO updateProjectRequestDTO) {
        Project project = projectRepository.findById(id).orElse(null);
        if(project == null) {
            throw new ResourceNotFoundException("Project", "id", id);
        }

        Developer owner = developerRepository.findById(updateProjectRequestDTO.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", updateProjectRequestDTO.getOwnerId()
                ));

        project.setProjectTitle(updateProjectRequestDTO.getProjectTitle());
        project.setDescription(updateProjectRequestDTO.getDescription());
        project.setGithubUrl(updateProjectRequestDTO.getGithubUrl());
        project.setOwner(owner);
        replaceTechStack(project, skillResolver.resolve(updateProjectRequestDTO.getTechStack()));
        replaceMembers(project, owner, updateProjectRequestDTO.getMemberIds());

        Project savedProject = projectRepository.save(project);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO patchProjectRequestDTO) {
        Project project = projectRepository.findById(id).orElse(null);
        if(project == null) {
            throw new ResourceNotFoundException("Project", "id", id);
        }

        if(patchProjectRequestDTO.isProjectTitlePresent()) {
            if(patchProjectRequestDTO.getProjectTitle() == null || patchProjectRequestDTO.getProjectTitle().isBlank()) {
                throw new IllegalArgumentException("projectTitle cannot be null or blank");
            }
            project.setProjectTitle(patchProjectRequestDTO.getProjectTitle());
        }

        if(patchProjectRequestDTO.isDescriptionPresent()) {
            if(patchProjectRequestDTO.getDescription() == null || patchProjectRequestDTO.getDescription().isBlank()) {
                throw new IllegalArgumentException("description cannot be null or blank");
            }
            project.setDescription(patchProjectRequestDTO.getDescription());
        }

        // explicit null clears the URL
        if(patchProjectRequestDTO.isGithubUrlPresent()) {
            project.setGithubUrl(patchProjectRequestDTO.getGithubUrl());
        }

        if(patchProjectRequestDTO.isOwnerIdPresent()) {
            if(patchProjectRequestDTO.getOwnerId() == null) {
                throw new IllegalArgumentException("ownerId cannot be null");
            }
            Developer owner = developerRepository.findById(patchProjectRequestDTO.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Developer", "id", patchProjectRequestDTO.getOwnerId()
                    ));
            project.setOwner(owner);
            // keep current extra members, just make sure the new owner is OWNER
            replaceMembers(project, owner, currentExtraMemberIds(project, owner));
        }

        if(patchProjectRequestDTO.isTechStackPresent()) {
            if(patchProjectRequestDTO.getTechStack() == null) {
                throw new IllegalArgumentException("techStack cannot be null. Omit the field or send an empty list");
            }
            replaceTechStack(project, skillResolver.resolve(patchProjectRequestDTO.getTechStack()));
        }

        if(patchProjectRequestDTO.isMemberIdsPresent()) {
            if(patchProjectRequestDTO.getMemberIds() == null) {
                throw new IllegalArgumentException("memberIds cannot be null. Omit the field or send an empty list");
            }
            replaceMembers(project, project.getOwner(), patchProjectRequestDTO.getMemberIds());
        }

        Project savedProject = projectRepository.save(project);
        return ProjectResponseDTO.from(savedProject);
    }

    private void replaceTechStack(Project project, List<Skill> skills) {
        if(project.getTechStack() == null) {
            project.setTechStack(skills);
            return;
        }
        project.getTechStack().clear();
        if(skills != null && !skills.isEmpty()) {
            project.setTechStack(skills);
        }
    }

    /**
     * Owner is always stored as OWNER.
     * Extra memberIds are stored as CONTRIBUTOR.
     * We update existing ProjectMember rows in place so the unique
     * (developer_id, project_id) constraint doesn't fire on PUT/PATCH.
     */
    private void replaceMembers(Project project, Developer owner, List<Long> memberIds) {
        List<Long> wanted = new ArrayList<>();
        wanted.add(owner.getDeveloperId());
        if(memberIds != null) {
            for(Long memberId : memberIds) {
                if(memberId == null) {
                    throw new IllegalArgumentException("memberIds cannot contain null");
                }
                if(!wanted.contains(memberId)) {
                    wanted.add(memberId);
                }
            }
        }

        if(project.getMembers() == null) {
            List<ProjectMember> created = new ArrayList<>();
            for(Long developerId : wanted) {
                Developer developer = developerId.equals(owner.getDeveloperId())
                        ? owner
                        : developerRepository.findById(developerId)
                        .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
                ProjectMemberRole role = developerId.equals(owner.getDeveloperId())
                        ? ProjectMemberRole.OWNER
                        : ProjectMemberRole.CONTRIBUTOR;
                created.add(new ProjectMember(developer, project, role));
            }
            project.addMembers(created);
            return;
        }

        project.getMembers().removeIf(member ->
                member.getDeveloper() == null
                        || !wanted.contains(member.getDeveloper().getDeveloperId()));

        for(ProjectMember member : project.getMembers()) {
            Long developerId = member.getDeveloper().getDeveloperId();
            if(developerId.equals(owner.getDeveloperId())) {
                member.setRole(ProjectMemberRole.OWNER);
            } else {
                member.setRole(ProjectMemberRole.CONTRIBUTOR);
            }
        }

        for(Long developerId : wanted) {
            boolean alreadyThere = false;
            for(ProjectMember member : project.getMembers()) {
                if(member.getDeveloper().getDeveloperId().equals(developerId)) {
                    alreadyThere = true;
                    break;
                }
            }
            if(alreadyThere) {
                continue;
            }
            Developer developer = developerId.equals(owner.getDeveloperId())
                    ? owner
                    : developerRepository.findById(developerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
            ProjectMemberRole role = developerId.equals(owner.getDeveloperId())
                    ? ProjectMemberRole.OWNER
                    : ProjectMemberRole.CONTRIBUTOR;
            project.getMembers().add(new ProjectMember(developer, project, role));
        }
    }

    private List<Long> currentExtraMemberIds(Project project, Developer owner) {
        List<Long> ids = new ArrayList<>();
        if(project.getMembers() == null) {
            return ids;
        }
        for(ProjectMember member : project.getMembers()) {
            if(member.getDeveloper() == null) {
                continue;
            }
            Long developerId = member.getDeveloper().getDeveloperId();
            if(!developerId.equals(owner.getDeveloperId())) {
                ids.add(developerId);
            }
        }
        return ids;
    }
}
