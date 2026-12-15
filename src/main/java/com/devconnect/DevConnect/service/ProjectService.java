// package com.devconnect.DevConnect.service;

// import com.devconnect.DevConnect.model.Project;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;

// import java.util.List;
// import java.util.Map;

// public interface ProjectService {

//     public List<Project> getAllProjects();

//     public Project getProjectById(Long projectId);

//     public List<Project> getProjectBySkill(String skill);

//     public List<Project> getProjectByDeveloperId(Long developerId);

//     public Project createProject(Project project);

//     public Project replaceProject(Long projectId, Project project);

//     public Project updateProject(Long projectId, Map<String, Object> updatedValues);
// }


package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;

import java.util.List;

public interface ProjectService {

    public List<ProjectResponse> getAllProjects();

    public ProjectResponse getProjectById(Long projectId);

    public List<ProjectResponse> getProjectBySkill(String skill);

    public List<ProjectResponse> getProjectByDeveloperId(Long developerId);

    public ProjectResponse createProject(CreateProjectRequest createProjectRequest);

    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest updateProjectRequest);

    public ProjectResponse updateProject(Long projectId, PatchProjectRequest patchProjectRequest);
}
