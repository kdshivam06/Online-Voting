package com.voting.votingApp.repository;

import com.voting.votingApp.model.Poll;
import com.voting.votingApp.model.User;
import com.voting.votingApp.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {

    boolean existsByUserAndPoll(User user, Poll poll);

    List<Vote> findByPoll(Poll poll);

    List<Vote> findByUser(User user);
}
