package com.voting.exception;

public class ElectionNotActiveException extends RuntimeException {
    public ElectionNotActiveException(Long electionId) {
        super(String.format("Election with id %s is not currently active", electionId));
    }
}
