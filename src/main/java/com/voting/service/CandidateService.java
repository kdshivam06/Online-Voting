package com.voting.service;

import com.voting.dto.CandidateRequest;
import com.voting.dto.CandidateResponse;
import com.voting.entity.Candidate;
import com.voting.entity.Election;
import com.voting.exception.ResourceNotFoundException;
import com.voting.repository.CandidateRepository;
import com.voting.repository.ElectionRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final ElectionRepository electionRepository;

    public CandidateService(CandidateRepository candidateRepository, ElectionRepository electionRepository) {
        this.candidateRepository = candidateRepository;
        this.electionRepository = electionRepository;
    }

    @Cacheable(value = "candidates", key = "#electionId")
    public List<CandidateResponse> getCandidatesByElection(Long electionId) {
        return candidateRepository.findByElectionId(electionId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public CandidateResponse getCandidateById(Long id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate", "id", id));
        return mapToResponse(candidate);
    }

    @CacheEvict(value = {"candidates", "results"}, allEntries = true)
    @Transactional
    public CandidateResponse createCandidate(CandidateRequest request) {
        Election election = electionRepository.findById(request.getElectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Election", "id", request.getElectionId()));

        Candidate candidate = Candidate.builder()
                .name(request.getName())
                .party(request.getParty())
                .election(election)
                .build();

        Candidate saved = candidateRepository.save(candidate);
        return mapToResponse(saved);
    }

    @CacheEvict(value = {"candidates", "results"}, allEntries = true)
    @Transactional
    public CandidateResponse updateCandidate(Long id, CandidateRequest request) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate", "id", id));

        candidate.setName(request.getName());
        candidate.setParty(request.getParty());

        if (request.getElectionId() != null && !request.getElectionId().equals(candidate.getElection().getId())) {
            Election election = electionRepository.findById(request.getElectionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Election", "id", request.getElectionId()));
            candidate.setElection(election);
        }

        Candidate saved = candidateRepository.save(candidate);
        return mapToResponse(saved);
    }

    @CacheEvict(value = {"candidates", "results"}, allEntries = true)
    @Transactional
    public void deleteCandidate(Long id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate", "id", id));
        candidateRepository.delete(candidate);
    }

    private CandidateResponse mapToResponse(Candidate candidate) {
        CandidateResponse response = new CandidateResponse();
        response.setId(candidate.getId());
        response.setName(candidate.getName());
        response.setParty(candidate.getParty());
        if (candidate.getElection() != null) {
            response.setElectionId(candidate.getElection().getId());
            response.setElectionTitle(candidate.getElection().getTitle());
        }
        return response;
    }
}
