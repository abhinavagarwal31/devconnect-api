// package com.devconnect.DevConnect.service;

// import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
// import com.devconnect.DevConnect.model.Developer;

// import java.util.List;
// import java.util.Map;
// import java.util.Optional;

// public interface DeveloperService {

//     /*
//     Retrieves all the developer profiles
//      */
//     List<Developer> getAllDevelopers();

//     /*
//     Retrieves a developer profile by ID
//      */
//     Optional<Developer> getDeveloperById(Long id);

//     /*
//     Search developers by skill(Case-Sensitive)
//      */
//     List<Developer> getDeveloperBySkill(String skill);

//     /*
//     Create a new Developer Profile
//      */
//     Developer createDeveloper(CreateDeveloperRequest createDeveloperRequest);

//     /*
//     Update the complete Developer Profile
//      */
//     Developer replaceDeveloper(Long id, Developer developer);

//     /*
//     Partially update a developer profile
//      */
//     Developer updateDeveloper(Long id, Map<String, Object> updates);



// }


package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {

    List<DeveloperResponse> getAllDevelopers();

    Optional<DeveloperResponse> getDeveloperById(Long id);

    List<DeveloperResponse> getDeveloperBySkill(String skill);

    DeveloperResponse createDeveloper(CreateDeveloperRequest createDeveloperRequest);

    DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest updateDeveloperRequest);

    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest patchDeveloperRequest);

}
