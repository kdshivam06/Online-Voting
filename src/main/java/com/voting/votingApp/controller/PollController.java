package com.voting.votingApp.controller;

import com.voting.votingApp.dto.PollRequest;
import com.voting.votingApp.dto.PollResponse;
import com.voting.votingApp.services.PollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/polls")
@Tag(name = "Polls", description = "Poll management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class PollController {

    private final PollService pollService;

    public PollController(PollService pollService) {
        this.pollService = pollService;
    }

    @PostMapping
    @Operation(summary = "Create a new poll", description = "Admin only - Creates a new poll with options")
    public ResponseEntity<PollResponse> createPoll(
            @Valid @RequestBody PollRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        PollResponse response = pollService.createPoll(request, userDetails.getUsername());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get all polls", description = "Returns a list of all polls")
    public ResponseEntity<List<PollResponse>> getAllPolls() {
        return ResponseEntity.ok(pollService.getAllPolls());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get poll by ID", description = "Returns a specific poll with its options and vote counts")
    public ResponseEntity<PollResponse> getPollById(@PathVariable Long id) {
        return ResponseEntity.ok(pollService.getPollById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a poll", description = "Admin only - Updates an existing poll")
    public ResponseEntity<PollResponse> updatePoll(
            @PathVariable Long id,
            @Valid @RequestBody PollRequest request) {
        return ResponseEntity.ok(pollService.updatePoll(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a poll", description = "Admin only - Deletes a poll and all its votes")
    public ResponseEntity<String> deletePoll(@PathVariable Long id) {
        pollService.deletePoll(id);
        return ResponseEntity.ok("Poll deleted successfully");
    }

    @GetMapping("/{id}/results")
    @Operation(summary = "Get poll results", description = "Returns poll results with vote counts per option")
    public ResponseEntity<PollResponse> getPollResults(@PathVariable Long id) {
        return ResponseEntity.ok(pollService.getPollResults(id));
    }
}
