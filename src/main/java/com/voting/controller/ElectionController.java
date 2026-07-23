package com.voting.controller;

import com.voting.dto.CandidateResponse;
import com.voting.dto.ElectionRequest;
import com.voting.dto.ElectionResponse;
import com.voting.dto.ElectionResultResponse;
import com.voting.service.CandidateService;
import com.voting.service.ElectionService;
import com.voting.service.VoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/elections")
@Tag(name = "Elections")
public class ElectionController {

    private final ElectionService electionService;
    private final VoteService voteService;
    private final CandidateService candidateService;

    public ElectionController(ElectionService electionService, VoteService voteService, CandidateService candidateService) {
        this.electionService = electionService;
        this.voteService = voteService;
        this.candidateService = candidateService;
    }

    @GetMapping
    @Operation(summary = "Get all elections")
    @ApiResponse(responseCode = "200", description = "List of all elections")
    public ResponseEntity<List<ElectionResponse>> getAllElections() {
        return ResponseEntity.ok(electionService.getAllElections());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get election by ID")
    @ApiResponse(responseCode = "200", description = "Election details")
    public ResponseEntity<ElectionResponse> getElectionById(@PathVariable Long id) {
        return ResponseEntity.ok(electionService.getElectionById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new election")
    @ApiResponse(responseCode = "201", description = "Election created")
    public ResponseEntity<ElectionResponse> createElection(@Valid @RequestBody ElectionRequest request) {
        return new ResponseEntity<>(electionService.createElection(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an election")
    @ApiResponse(responseCode = "200", description = "Election updated")
    public ResponseEntity<ElectionResponse> updateElection(@PathVariable Long id, @Valid @RequestBody ElectionRequest request) {
        return ResponseEntity.ok(electionService.updateElection(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an election")
    @ApiResponse(responseCode = "204", description = "Election deleted")
    public ResponseEntity<Void> deleteElection(@PathVariable Long id) {
        electionService.deleteElection(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/results")
    @Operation(summary = "Get results for an election")
    @ApiResponse(responseCode = "200", description = "Election results")
    public ResponseEntity<ElectionResultResponse> getElectionResults(@PathVariable Long id) {
        return ResponseEntity.ok(voteService.getElectionResults(id));
    }

    @GetMapping("/{id}/candidates")
    @Operation(summary = "Get candidates for an election")
    @ApiResponse(responseCode = "200", description = "List of candidates in election")
    public ResponseEntity<List<CandidateResponse>> getCandidatesByElection(@PathVariable Long id) {
        return ResponseEntity.ok(candidateService.getCandidatesByElection(id));
    }
}
