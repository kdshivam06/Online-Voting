package com.voting.votingApp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateVoteException extends RuntimeException {

    public DuplicateVoteException(String message) {
        super(message);
    }

    public DuplicateVoteException() {
        super("You have already voted in this poll. Only one vote per poll is allowed.");
    }
}
