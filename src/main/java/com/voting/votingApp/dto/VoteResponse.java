package com.voting.votingApp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoteResponse {

    private Long id;
    private String username;
    private Long pollId;
    private String pollQuestion;
    private Long optionId;
    private String optionText;
    private LocalDateTime votedAt;
}
