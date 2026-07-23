package com.voting.exception;

public class VoterAlreadyVotedException extends RuntimeException {
    public VoterAlreadyVotedException(Long electionId) {
        super(String.format("You have already voted in election with id: %s", electionId));
    }
}
