package com.voting.service;

import com.voting.dto.ElectionResultResponse;
import com.voting.dto.ElectionResultResponse.CandidateResult;
import com.voting.dto.VoteRequest;
import com.voting.dto.VoteResponse;
import com.voting.entity.Candidate;
import com.voting.entity.Election;
import com.voting.entity.User;
import com.voting.entity.Vote;
import com.voting.entity.enums.ElectionStatus;
import com.voting.exception.ElectionClosedException;
import com.voting.exception.ElectionNotActiveException;
import com.voting.exception.ResourceNotFoundException;
import com.voting.exception.VoterAlreadyVotedException;
import com.voting.repository.CandidateRepository;
import com.voting.repository.ElectionRepository;
import com.voting.repository.UserRepository;
import com.voting.repository.VoteRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class VoteService {

    private final VoteRepository voteRepository;
    private final UserRepository userRepository;
    private final CandidateRepository candidateRepository;
    private final ElectionRepository electionRepository;

    public VoteService(VoteRepository voteRepository, UserRepository userRepository,
                       CandidateRepository candidateRepository, ElectionRepository electionRepository) {
        this.voteRepository = voteRepository;
        this.userRepository = userRepository;
        this.candidateRepository = candidateRepository;
        this.electionRepository = electionRepository;
    }

    @CacheEvict(value = "results", allEntries = true)
    @Transactional
    public VoteResponse castVote(VoteRequest request, String voterEmail) {
        User voter = userRepository.findByEmail(voterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", voterEmail));

        Election election = electionRepository.findById(request.getElectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Election", "id", request.getElectionId()));

        if (election.getStatus() != ElectionStatus.ACTIVE) {
            throw new ElectionNotActiveException(election.getId());
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(election.getStartTime()) || now.isAfter(election.getEndTime())) {
            throw new ElectionClosedException(election.getId());
        }

        if (voteRepository.existsByVoterIdAndElectionId(voter.getId(), election.getId())) {
            throw new VoterAlreadyVotedException(election.getId());
        }

        Candidate candidate = candidateRepository.findById(request.getCandidateId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate", "id", request.getCandidateId()));

        if (!candidate.getElection().getId().equals(election.getId())) {
            throw new IllegalArgumentException("Candidate does not belong to this election");
        }

        Vote vote = Vote.builder()
                .voter(voter)
                .election(election)
                .candidate(candidate)
                .build();
        // timestamp is set automatically by @PrePersist

        Vote saved = voteRepository.save(vote);
        return mapToResponse(saved);
    }

    @Cacheable(value = "results", key = "#electionId")
    public ElectionResultResponse getElectionResults(Long electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new ResourceNotFoundException("Election", "id", electionId));

        List<Candidate> candidates = candidateRepository.findByElectionId(electionId);

        List<CandidateResult> candidateResults = candidates.stream().map(candidate -> {
            long voteCount = voteRepository.countByCandidateId(candidate.getId());
            return CandidateResult.builder()
                    .candidateId(candidate.getId())
                    .candidateName(candidate.getName())
                    .party(candidate.getParty())
                    .voteCount(voteCount)
                    .build();
        }).sorted((c1, c2) -> Long.compare(c2.getVoteCount(), c1.getVoteCount()))
        .collect(Collectors.toList());

        return ElectionResultResponse.builder()
                .electionId(election.getId())
                .electionTitle(election.getTitle())
                .results(candidateResults)
                .build();
    }

    private VoteResponse mapToResponse(Vote vote) {
        return VoteResponse.builder()
                .id(vote.getId())
                .voterEmail(vote.getVoter().getEmail())
                .candidateName(vote.getCandidate().getName())
                .electionTitle(vote.getElection().getTitle())
                .timestamp(vote.getTimestamp())
                .build();
    }
}
