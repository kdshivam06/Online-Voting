package com.voting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CandidateRequest {
    @NotBlank
    private String name;
    
    private String party;
    
    @NotNull
    private Long electionId;
}
