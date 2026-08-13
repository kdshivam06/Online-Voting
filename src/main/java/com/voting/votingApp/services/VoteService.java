package com.voting.votingApp.services;

import com.voting.votingApp.dto.VoteRequest;
import com.voting.votingApp.dto.VoteResponse;
import com.voting.votingApp.exception.BadRequestException;
import com.voting.votingApp.exception.DuplicateVoteException;
import com.voting.votingApp.exception.ResourceNotFoundException;
import com.voting.votingApp.model.Poll;
import com.voting.votingApp.model.PollOption;
import com.voting.votingApp.model.User;
import com.voting.votingApp.repository.PollOptionRepository;
import com.voting.votingApp.repository.PollRepository;
import com.voting.votingApp.repository.UserRepository;
import com.voting.votingApp.repository.VoteRepository;
import com.voting.votingApp.model.Vote;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VoteService {

    private final VoteRepository voteRepository;
    private final PollRepository pollRepository;
    private final PollOptionRepository pollOptionRepository;
    private final UserRepository userRepository;

    public VoteService(VoteRepository voteRepository,
                       PollRepository pollRepository,
                       PollOptionRepository pollOptionRepository,
                       UserRepository userRepository) {
        this.voteRepository = voteRepository;
        this.pollRepository = pollRepository;
        this.pollOptionRepository = pollOptionRepository;
        this.userRepository = userRepository;
    }

    @CacheEvict(value = "polls", allEntries = true)
    @Transactional
    public VoteResponse castVote(VoteRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Poll poll = pollRepository.findById(request.getPollId())
                .orElseThrow(() -> new ResourceNotFoundException("Poll", "id", request.getPollId()));

        // Check if poll is active and within time window
        LocalDateTime now = LocalDateTime.now();
        if (!poll.isActive()) {
            throw new BadRequestException("This poll is no longer active");
        }
        if (now.isBefore(poll.getStartTime())) {
            throw new BadRequestException("This poll has not started yet");
        }
        if (now.isAfter(poll.getEndTime())) {
            throw new BadRequestException("This poll has already ended");
        }

        // Enforce one-vote constraint
        if (voteRepository.existsByUserAndPoll(user, poll)) {
            throw new DuplicateVoteException();
        }

        PollOption selectedOption = pollOptionRepository.findById(request.getOptionId())
                .orElseThrow(() -> new ResourceNotFoundException("PollOption", "id", request.getOptionId()));

        // Verify option belongs to this poll
        if (!selectedOption.getPoll().getId().equals(poll.getId())) {
            throw new BadRequestException("Selected option does not belong to this poll");
        }

        // Create and save vote
        Vote vote = new Vote();
        vote.setUser(user);
        vote.setPoll(poll);
        vote.setSelectedOption(selectedOption);
        vote.setVotedAt(LocalDateTime.now());

        Vote saved = voteRepository.save(vote);

        // Increment vote count on the option
        selectedOption.setVoteCount(selectedOption.getVoteCount() + 1);
        pollOptionRepository.save(selectedOption);

        return mapToResponse(saved);
    }

    public List<VoteResponse> getVotesByPoll(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll", "id", pollId));

        return voteRepository.findByPoll(poll).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private VoteResponse mapToResponse(Vote vote) {
        VoteResponse response = new VoteResponse();
        response.setId(vote.getId());
        response.setUsername(vote.getUser().getUsername());
        response.setPollId(vote.getPoll().getId());
        response.setPollQuestion(vote.getPoll().getQuestion());
        response.setOptionId(vote.getSelectedOption().getId());
        response.setOptionText(vote.getSelectedOption().getOptionText());
        response.setVotedAt(vote.getVotedAt());
        return response;
    }
}
