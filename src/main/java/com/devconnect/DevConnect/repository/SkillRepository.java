package com.devconnect.DevConnect.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devconnect.DevConnect.model.Skill;

public interface SkillRepository extends JpaRepository<Skill, Long>{
    Optional<Skill> findFirstByNameIgnoreCase(String name);
    
}
