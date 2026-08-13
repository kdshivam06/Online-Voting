package com.voting.votingApp.repository;

import com.voting.votingApp.model.Poll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PollRepository extends JpaRepository<Poll, Long> {

    List<Poll> findByActiveTrue();

    List<Poll> findByCreatedById(Long userId);
}
