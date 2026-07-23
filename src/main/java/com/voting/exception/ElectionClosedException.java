package com.voting.exception;

public class ElectionClosedException extends RuntimeException {
    public ElectionClosedException(Long electionId) {
        super(String.format("Election with id %s is closed", electionId));
    }
}
