// package com.devconnect.DevConnect.controller;

// import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
// import com.devconnect.DevConnect.model.Developer;
// import com.devconnect.DevConnect.service.DeveloperService;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;

// import java.util.ArrayList;
// import java.util.List;
// import java.util.Map;
// import java.util.Optional;
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.atomic.AtomicLong;

// @RestController
// @RequestMapping("/api/v1/developers")
// public class DeveloperController {

//     private final DeveloperService developerService;

//     DeveloperController(DeveloperService developerService) {
//         this.developerService = developerService;
//     }


//     @GetMapping
//     public List<Developer> getAllDevelopers() {

//         return ResponseEntity.ok(developerService.getAllDevelopers()).getBody();
//     }

//     // Path Variable
//     @GetMapping("/{id}")
//     public ResponseEntity<Developer> getDeveloperByID(@PathVariable Long id) {
//         Optional<Developer> developer = developerService.getDeveloperById(id);

//         if(developer.isEmpty()) {
//             return ResponseEntity.notFound().build();
//         }

//         return ResponseEntity.ok(developer.get());

//     }

//     @GetMapping("/search")
//     public List<Developer> getDevelopersBySkill(
//             @RequestParam String skill,
//             @RequestParam(required = false) String name,
//             @RequestParam(defaultValue = "0") int cpunt
//     ) {

//         return ResponseEntity.ok().body(developerService.getDeveloperBySkill(skill)).getBody();
//     }

//     @PostMapping

//     public ResponseEntity<Developer> createDeveloper(
//             @RequestBody CreateDeveloperRequest createDeveloperRequest) {

//         Developer newDeveloper = developerService.createDeveloper(developer);
//         if(newDeveloper == null) {
//             return ResponseEntity.status(HttpStatus.CONFLICT).build();
//         }


//         return ResponseEntity.status(HttpStatus.CREATED).
//                 body(newDeveloper);
//     }

//     @PutMapping("/{id}")
//     public ResponseEntity<Developer> replaceDeveloper(@PathVariable Long id, @RequestBody Developer developer) {

//         return ResponseEntity.ok(developerService.replaceDeveloper(id, developer));
//     }

//     @PatchMapping("/{id}")
//     public ResponseEntity<Developer> updateDeveloper(@PathVariable Long id,
//                                                      @RequestBody Map<String, Object> updates) {
//         return ResponseEntity.ok(developerService.updateDeveloper(id, updates));
//     }

// }


package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponse>> getAllDevelopers() {

        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperByID(@PathVariable Long id) {
        Optional<DeveloperResponse> developer = developerService.getDeveloperById(id);

        if(developer.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(developer.get());

    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponse>> getDevelopersBySkill(@RequestParam String skill) {

        return ResponseEntity.ok(developerService.getDeveloperBySkill(skill));
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequest createDeveloperRequest) {

        DeveloperResponse newDeveloper = developerService.createDeveloper(createDeveloperRequest);
        if(newDeveloper == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(newDeveloper);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(@PathVariable Long id,
                                                              @Valid @RequestBody UpdateDeveloperRequest updateDeveloperRequest) {
        DeveloperResponse newDeveloper = developerService.replaceDeveloper(id, updateDeveloperRequest);
        if(newDeveloper == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(newDeveloper);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(@PathVariable Long id,
                                                             @Valid @RequestBody PatchDeveloperRequest patchDeveloperRequest) {
        DeveloperResponse newDeveloper = developerService.updateDeveloper(id, patchDeveloperRequest);
        if(newDeveloper == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(newDeveloper);
    }

}
