package com.example.springboot101.repository;

import com.example.springboot101.entity.Invitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvitationRepository extends JpaRepository<Invitation, Long> {
    Optional<Invitation> findByUserId(Long userId);
    Optional<Invitation> findByCode(String code);
}
