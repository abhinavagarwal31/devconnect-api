package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import java.util.List;

public record PatchDeveloperRequest(
        @Size(min = 2, max = 100) String name,
        @Email @Size(min = 1, max = 100) String email,
        @Size(min = 1, max = 255) String phoneNumber,
        @Size(min = 1, max = 1000) String bio,
        @Size(max = 255) String city,
        @PositiveOrZero @Max(60) Double yearsOfExperience,
        @Size(max = 255) String githubUrl,
        @Size(max = 255) String linkedInUrl,
        List<String> skills
) {}