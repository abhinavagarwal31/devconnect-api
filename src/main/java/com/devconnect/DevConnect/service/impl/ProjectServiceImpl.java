// package com.devconnect.DevConnect.service.impl;

// import com.devconnect.DevConnect.model.Developer;
// import com.devconnect.DevConnect.model.Project;
// import com.devconnect.DevConnect.service.ProjectService;
// import org.springframework.stereotype.Service;

// import java.util.List;
// import java.util.Map;
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.atomic.AtomicLong;

// @Service
// public class ProjectServiceImpl implements ProjectService {

//     // In Memory Storage
//     // ConcurrentHashMap - Thread safe hashmap - safe for concurrent requests.
//     private final Map<Long, Developer> projectStore = new ConcurrentHashMap<>();
//     private final AtomicLong idCounter = new AtomicLong(1);


//     @Override
//     public List<Project> getAllProjects() {
//         return List.of();
//     }

//     @Override
//     public Project getProjectById(Long projectId) {
//         return null;
//     }

//     @Override
//     public List<Project> getProjectBySkill(String skill) {
//         return List.of();
//     }

//     @Override
//     public List<Project> getProjectByDeveloperId(Long developerId) {
//         return List.of();
//     }

//     @Override
//     public Project createProject(Project project) {
//         return null;
//     }

//     @Override
//     public Project replaceProject(Long projectId, Project project) {
//         return null;
//     }

//     @Override
//     public Project updateProject(Long projectId, Map<String, Object> updatedValues) {
//         return null;
//     }
// }


package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.SkillSummary;
import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return toResponseList(projectRepository.findAll());
    }

    @Override
    public ProjectResponse getProjectById(Long projectId) {
        Optional<Project> project = projectRepository.findById(projectId);

        if(project.isEmpty()) {
            return null;
        }

        return toResponse(project.get());
    }

    @Override
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return toResponseList(projectRepository.findBySkill(skill.trim()));
    }

    @Override
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if(!developerRepository.existsById(developerId)) {
            return null;
        }

        return toResponseList(projectRepository.findByDeveloperId(developerId));
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest createProjectRequest) {
        Developer owner = getDeveloper(createProjectRequest.ownerId());

        if(projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCase(owner.getId(), createProjectRequest.projectTitle())) {
            return null;
        }

        Project project = new Project();
        project.setProjectTitle(createProjectRequest.projectTitle());
        project.setProjectDescription(createProjectRequest.projectDescription());
        project.setProjectOwner(owner);
        project.setGitHubUrl(createProjectRequest.gitHubUrl());
        project.setSkills(getSkillNames(createProjectRequest.skills()));
        project.setTechStack(getTechStack(createProjectRequest.techStackIds()));
        setProjectMembers(project, createProjectRequest.memberIds());

        return toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest updateProjectRequest) {
        Optional<Project> existingProject = projectRepository.findById(projectId);

        if(existingProject.isEmpty()) {
            return null;
        }

        Developer owner = getDeveloper(updateProjectRequest.ownerId());
        checkDuplicate(projectId, owner.getId(), updateProjectRequest.projectTitle());

        Project project = existingProject.get();
        project.setProjectTitle(updateProjectRequest.projectTitle());
        project.setProjectDescription(updateProjectRequest.projectDescription());
        project.setProjectOwner(owner);
        project.setGitHubUrl(updateProjectRequest.gitHubUrl());
        project.setSkills(getSkillNames(updateProjectRequest.skills()));
        project.setTechStack(getTechStack(updateProjectRequest.techStackIds()));
        setProjectMembers(project, updateProjectRequest.memberIds());
        projectRepository.flush();

        return toResponse(project);
    }

    @Override
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest patchProjectRequest) {
        Optional<Project> existingProject = projectRepository.findById(projectId);

        if(existingProject.isEmpty()) {
            return null;
        }

        Project project = existingProject.get();
        Developer owner = project.getProjectOwner();
        String projectTitle = project.getProjectTitle();

        if(patchProjectRequest.ownerId() != null) {
            owner = getDeveloper(patchProjectRequest.ownerId());
        }
        if(patchProjectRequest.projectTitle() != null) {
            projectTitle = patchProjectRequest.projectTitle();
        }

        checkDuplicate(projectId, owner.getId(), projectTitle);

        project.setProjectOwner(owner);
        project.setProjectTitle(projectTitle);
        if(patchProjectRequest.projectDescription() != null) {
            project.setProjectDescription(patchProjectRequest.projectDescription());
        }
        if(patchProjectRequest.gitHubUrl() != null) {
            project.setGitHubUrl(patchProjectRequest.gitHubUrl());
        }
        if(patchProjectRequest.skills() != null) {
            project.setSkills(getSkillNames(patchProjectRequest.skills()));
        }
        if(patchProjectRequest.techStackIds() != null) {
            project.setTechStack(getTechStack(patchProjectRequest.techStackIds()));
        }
        if(patchProjectRequest.memberIds() != null) {
            setProjectMembers(project, patchProjectRequest.memberIds());
        }
        projectRepository.flush();

        return toResponse(project);
    }

    private Developer getDeveloper(Long developerId) {
        Optional<Developer> developer = developerRepository.findById(developerId);

        if(developer.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return developer.get();
    }

    private void checkDuplicate(Long projectId, Long ownerId, String projectTitle) {
        if(projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCaseAndProjectIdNot(ownerId, projectTitle, projectId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    private List<String> getSkillNames(List<String> names) {
        List<String> skills = new ArrayList<>();
        if(names == null) {
            return skills;
        }

        for(String name : names) {
            if(name != null && !name.isBlank() && !skills.contains(name.trim())) {
                skills.add(name.trim());
            }
        }

        return skills;
    }

    private List<Skill> getTechStack(List<Long> skillIds) {
        List<Skill> techStack = new ArrayList<>();
        if(skillIds == null) {
            return techStack;
        }

        for(Long skillId : new LinkedHashSet<>(skillIds)) {
            if(skillId == null) {
                continue;
            }

            Optional<Skill> skill = skillRepository.findById(skillId);
            if(skill.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
            techStack.add(skill.get());
        }

        return techStack;
    }

    private void setProjectMembers(Project project, List<Long> memberIds) {
        Set<Long> newMemberIds = new LinkedHashSet<>();
        if(memberIds != null) {
            newMemberIds.addAll(memberIds);
        }
        newMemberIds.remove(null);

        project.getMembers().removeIf(member -> !newMemberIds.contains(member.getDeveloper().getId()));
        for(ProjectMember member : project.getMembers()) {
            newMemberIds.remove(member.getDeveloper().getId());
        }

        for(Long memberId : newMemberIds) {
            ProjectMember member = new ProjectMember();
            member.setDeveloper(getDeveloper(memberId));
            member.setProject(project);
            member.setRole(ProjectMemberRole.MEMBER);
            project.getMembers().add(member);
        }
    }

    private List<ProjectResponse> toResponseList(List<Project> projects) {
        List<ProjectResponse> responses = new ArrayList<>();
        for(Project project : projects) {
            responses.add(toResponse(project));
        }

        return responses;
    }

    private ProjectResponse toResponse(Project project) {
        List<SkillSummary> techStack = new ArrayList<>();
        for(Skill skill : project.getTechStack()) {
            techStack.add(new SkillSummary(skill.getId(), skill.getName(), skill.getCategory()));
        }

        List<ProjectResponse.MemberSummary> members = new ArrayList<>();
        for(ProjectMember member : project.getMembers()) {
            members.add(new ProjectResponse.MemberSummary(
                    member.getDeveloper().getId(),
                    member.getDeveloper().getName(),
                    member.getRole()
            ));
        }

        Developer owner = project.getProjectOwner();

        return new ProjectResponse(
                project.getProjectId(),
                project.getProjectTitle(),
                project.getProjectDescription(),
                project.getGitHubUrl(),
                new ArrayList<>(project.getSkills()),
                techStack,
                new ProjectResponse.OwnerSummary(owner.getId(), owner.getName()),
                members,
                project.getProjectCreatedAt()
        );
    }
}
