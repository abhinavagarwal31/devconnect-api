package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import java.util.List;

public record CreateProjectRequest(
        @NotBlank @Size(max = 255) String projectTitle,
        @NotBlank @Size(max = 255) String projectDescription,
        @NotNull Long ownerId,
        @Size(max = 255) String gitHubUrl,
        List<String> skills,
        List<Long> techStackIds,
        List<Long> memberIds
) {}
