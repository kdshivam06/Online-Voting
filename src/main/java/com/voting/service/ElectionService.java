package com.voting.service;

import com.voting.dto.ElectionRequest;
import com.voting.dto.ElectionResponse;
import com.voting.entity.Election;
import com.voting.entity.enums.ElectionStatus;
import com.voting.exception.ResourceNotFoundException;
import com.voting.repository.ElectionRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ElectionService {

    private final ElectionRepository electionRepository;

    public ElectionService(ElectionRepository electionRepository) {
        this.electionRepository = electionRepository;
    }

    @Cacheable(value = "elections", key = "'all'")
    public List<ElectionResponse> getAllElections() {
        return electionRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "elections", key = "#id")
    public ElectionResponse getElectionById(Long id) {
        Election election = electionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Election", "id", id));
        return mapToResponse(election);
    }

    @CacheEvict(value = "elections", allEntries = true)
    @Transactional
    public ElectionResponse createElection(ElectionRequest request) {
        Election election = new Election();
        election.setTitle(request.getTitle());
        election.setDescription(request.getDescription());
        election.setStartTime(request.getStartTime());
        election.setEndTime(request.getEndTime());
        election.setStatus(request.getStatus() != null ? request.getStatus() : ElectionStatus.UPCOMING);
        
        Election saved = electionRepository.save(election);
        return mapToResponse(saved);
    }

    @CacheEvict(value = {"elections", "results"}, allEntries = true)
    @Transactional
    public ElectionResponse updateElection(Long id, ElectionRequest request) {
        Election election = electionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Election", "id", id));
        
        election.setTitle(request.getTitle());
        election.setDescription(request.getDescription());
        election.setStartTime(request.getStartTime());
        election.setEndTime(request.getEndTime());
        if (request.getStatus() != null) {
            election.setStatus(request.getStatus());
        }
        
        Election saved = electionRepository.save(election);
        return mapToResponse(saved);
    }

    @CacheEvict(value = {"elections", "candidates", "results"}, allEntries = true)
    @Transactional
    public void deleteElection(Long id) {
        Election election = electionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Election", "id", id));
        electionRepository.delete(election);
    }

    private ElectionResponse mapToResponse(Election election) {
        ElectionResponse response = new ElectionResponse();
        response.setId(election.getId());
        response.setTitle(election.getTitle());
        response.setDescription(election.getDescription());
        response.setStartTime(election.getStartTime());
        response.setEndTime(election.getEndTime());
        response.setStatus(election.getStatus().name());
        return response;
    }
}
