package com.voting.controller;

import com.voting.dto.VoteRequest;
import com.voting.dto.VoteResponse;
import com.voting.service.VoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/votes")
@Tag(name = "Votes")
public class VoteController {

    private final VoteService voteService;

    public VoteController(VoteService voteService) {
        this.voteService = voteService;
    }

    @PostMapping
    @PreAuthorize("hasRole('VOTER')")
    @Operation(summary = "Cast a vote")
    @ApiResponse(responseCode = "201", description = "Vote recorded")
    public ResponseEntity<VoteResponse> castVote(@Valid @RequestBody VoteRequest request) {
        String voterEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        return new ResponseEntity<>(voteService.castVote(request, voterEmail), HttpStatus.CREATED);
    }
}
