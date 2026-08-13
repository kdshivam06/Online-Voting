package com.voting.votingApp.controller;

import com.voting.votingApp.dto.VoteRequest;
import com.voting.votingApp.dto.VoteResponse;
import com.voting.votingApp.services.VoteService;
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
@RequestMapping("/api/votes")
@Tag(name = "Votes", description = "Voting endpoints")
@SecurityRequirement(name = "bearerAuth")
public class VoteController {

    private final VoteService voteService;

    public VoteController(VoteService voteService) {
        this.voteService = voteService;
    }

    @PostMapping
    @Operation(summary = "Cast a vote", description = "Voter only - Cast a vote in a poll (one vote per poll)")
    public ResponseEntity<VoteResponse> castVote(
            @Valid @RequestBody VoteRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        VoteResponse response = voteService.castVote(request, userDetails.getUsername());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/poll/{pollId}")
    @Operation(summary = "Get votes for a poll", description = "Returns all votes cast in a specific poll")
    public ResponseEntity<List<VoteResponse>> getVotesByPoll(@PathVariable Long pollId) {
        return ResponseEntity.ok(voteService.getVotesByPoll(pollId));
    }
}
