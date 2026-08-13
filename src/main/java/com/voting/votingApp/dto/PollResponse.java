package com.voting.votingApp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PollResponse implements Serializable {

    private Long id;
    private String question;
    private String description;
    private String createdBy;
    private List<OptionResponse> options;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean active;
    private LocalDateTime createdAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptionResponse implements Serializable {
        private Long id;
        private String optionText;
        private int voteCount;
    }
}
