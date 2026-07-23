package com.voting.repository;

import com.voting.entity.Election;
import com.voting.entity.enums.ElectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ElectionRepository extends JpaRepository<Election, Long> {
    List<Election> findByStatus(ElectionStatus status);
}
