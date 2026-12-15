package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.SkillSummary;
import com.devconnect.DevConnect.model.ProjectMemberRole;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponse(
        Long projectId, String projectTitle, String projectDescription, String gitHubUrl,
        List<String> skills, List<SkillSummary> techStack,
        OwnerSummary owner, List<MemberSummary> members, LocalDateTime projectCreatedAt
) {

    public record OwnerSummary(Long id, String name) {}

    public record MemberSummary(Long developerId, String name, ProjectMemberRole role) {}
}
