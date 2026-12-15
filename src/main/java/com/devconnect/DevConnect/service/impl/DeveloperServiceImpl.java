// package com.devconnect.DevConnect.service.impl;

// import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
// import com.devconnect.DevConnect.model.Developer;
// import com.devconnect.DevConnect.repository.DeveloperRepository;
// import com.devconnect.DevConnect.service.DeveloperService;
// import org.springframework.stereotype.Service;

// import javax.swing.text.html.Option;
// import java.util.ArrayList;
// import java.util.List;
// import java.util.Map;
// import java.util.Optional;
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.atomic.AtomicLong;

// @Service
// public class DeveloperServiceImpl implements DeveloperService {

//     private final DeveloperRepository developerRepository;

//     public DeveloperServiceImpl(DeveloperRepository developerRepository) {
//         this.developerRepository = developerRepository;
//     }

//     @Override
//     public List<Developer> getAllDevelopers() {
//         return developerRepository.findAll();
//     }

//     @Override
//     public Optional<Developer> getDeveloperById(Long id) {
//         return developerRepository.findById(id);
//     }

//     @Override
//     public List<Developer> getDeveloperBySkill(String skill) {
//         return developerRepository.getDeveloperBySkill(skill);
//     }

//     @Override
//     public Developer createDeveloper(CreateDeveloperRequest createDeveloperRequest) {

//         if(developerRepository.findByEmail(developer.getEmail()).isPresent() ||
//         developerRepository.findByPhoneNumber(developer.getPhoneNumber()).isPresent()) {
//             return null;
//         }

//         return developerRepository.save(developer);
//     }

//     @Override
//     public Developer replaceDeveloper(Long id, Developer developer) {
//         if(!developerStore.containsKey(id)) {
//             return null;
//         }
//         developerStore.remove(id);
//         developerStore.put(id, developer);

//         return developer;
//     }

//     @Override
//     public Developer updateDeveloper(Long id, Map<String, Object> updates) {
//         if(!developerStore.containsKey(id)) {
//             return new Developer();
//         }


//     }

//     public Developer updateDeveloperName(Long id, String name) {

//     }

//     public Developer updateDeveloperEmail(Long id, String email) {

//     }

// }


package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.SkillSummary;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        return toResponseList(developerRepository.findAll());
    }

    @Override
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        Optional<Developer> developer = developerRepository.findById(id);

        if(developer.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(toResponse(developer.get()));
    }

    @Override
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return toResponseList(developerRepository.getDeveloperBySkill(skill.trim()));
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest createDeveloperRequest) {

        if(developerRepository.findByEmail(createDeveloperRequest.email()).isPresent() ||
        developerRepository.findByPhoneNumber(createDeveloperRequest.phoneNumber()).isPresent()) {
            return null;
        }

        Developer developer = new Developer(
                createDeveloperRequest.name(),
                createDeveloperRequest.email(),
                createDeveloperRequest.phoneNumber()
        );
        developer.setBio(createDeveloperRequest.bio());
        developer.setCity(createDeveloperRequest.city());
        developer.setYearsOfExperience(createDeveloperRequest.yearsOfExperience());
        developer.setGithubInURL(createDeveloperRequest.githubUrl());
        developer.setLinkedInURL(createDeveloperRequest.linkedInUrl());
        developer.setSkills(getSkillsByName(createDeveloperRequest.skills()));

        return toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest updateDeveloperRequest) {
        Optional<Developer> existingDeveloper = developerRepository.findById(id);

        if(existingDeveloper.isEmpty()) {
            return null;
        }

        checkDuplicate(id, updateDeveloperRequest.email(), updateDeveloperRequest.phoneNumber());

        Developer developer = existingDeveloper.get();
        developer.setName(updateDeveloperRequest.name());
        developer.setEmail(updateDeveloperRequest.email());
        developer.setPhoneNumber(updateDeveloperRequest.phoneNumber());
        developer.setBio(updateDeveloperRequest.bio());
        developer.setCity(updateDeveloperRequest.city());
        developer.setYearsOfExperience(updateDeveloperRequest.yearsOfExperience());
        developer.setGithubInURL(updateDeveloperRequest.githubUrl());
        developer.setLinkedInURL(updateDeveloperRequest.linkedInUrl());
        developer.setSkills(getSkillsByName(updateDeveloperRequest.skills()));
        developerRepository.flush();

        return toResponse(developer);
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest patchDeveloperRequest) {
        Optional<Developer> existingDeveloper = developerRepository.findById(id);

        if(existingDeveloper.isEmpty()) {
            return null;
        }

        checkDuplicate(id, patchDeveloperRequest.email(), patchDeveloperRequest.phoneNumber());

        Developer developer = existingDeveloper.get();
        if(patchDeveloperRequest.name() != null) {
            developer.setName(patchDeveloperRequest.name());
        }
        if(patchDeveloperRequest.email() != null) {
            developer.setEmail(patchDeveloperRequest.email());
        }
        if(patchDeveloperRequest.phoneNumber() != null) {
            developer.setPhoneNumber(patchDeveloperRequest.phoneNumber());
        }
        if(patchDeveloperRequest.bio() != null) {
            developer.setBio(patchDeveloperRequest.bio());
        }
        if(patchDeveloperRequest.city() != null) {
            developer.setCity(patchDeveloperRequest.city());
        }
        if(patchDeveloperRequest.yearsOfExperience() != null) {
            developer.setYearsOfExperience(patchDeveloperRequest.yearsOfExperience());
        }
        if(patchDeveloperRequest.githubUrl() != null) {
            developer.setGithubInURL(patchDeveloperRequest.githubUrl());
        }
        if(patchDeveloperRequest.linkedInUrl() != null) {
            developer.setLinkedInURL(patchDeveloperRequest.linkedInUrl());
        }
        if(patchDeveloperRequest.skills() != null) {
            developer.setSkills(getSkillsByName(patchDeveloperRequest.skills()));
        }
        developerRepository.flush();

        return toResponse(developer);
    }

    private void checkDuplicate(Long id, String email, String phoneNumber) {
        Optional<Developer> sameEmail = developerRepository.findByEmail(email);
        Optional<Developer> samePhoneNumber = developerRepository.findByPhoneNumber(phoneNumber);

        if((sameEmail.isPresent() && !sameEmail.get().getId().equals(id)) ||
        (samePhoneNumber.isPresent() && !samePhoneNumber.get().getId().equals(id))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    private List<Skill> getSkillsByName(List<String> names) {
        List<Skill> skills = new ArrayList<>();
        if(names == null) {
            return skills;
        }

        for(String name : names) {
            if(name == null || name.isBlank()) {
                continue;
            }

            Optional<Skill> existingSkill = skillRepository.findFirstByNameIgnoreCase(name.trim());
            Skill skill;
            if(existingSkill.isPresent()) {
                skill = existingSkill.get();
            }else{
                skill = skillRepository.save(new Skill(name.trim()));
            }

            if(!skills.contains(skill)) {
                skills.add(skill);
            }
        }

        return skills;
    }

    private List<DeveloperResponse> toResponseList(List<Developer> developers) {
        List<DeveloperResponse> responses = new ArrayList<>();
        for(Developer developer : developers) {
            responses.add(toResponse(developer));
        }

        return responses;
    }

    private DeveloperResponse toResponse(Developer developer) {
        List<SkillSummary> skills = new ArrayList<>();
        for(Skill skill : developer.getSkills()) {
            skills.add(new SkillSummary(skill.getId(), skill.getName(), skill.getCategory()));
        }

        return new DeveloperResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                developer.getYearsOfExperience(),
                developer.getGithubInURL(),
                developer.getLinkedInURL(),
                skills,
                developer.getCreatedAt(),
                developer.getUpdatedAt()
        );
    }

}
