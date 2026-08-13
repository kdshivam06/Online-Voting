package com.voting.votingApp.services;

import com.voting.votingApp.dto.PollRequest;
import com.voting.votingApp.dto.PollResponse;
import com.voting.votingApp.exception.BadRequestException;
import com.voting.votingApp.exception.ResourceNotFoundException;
import com.voting.votingApp.model.Poll;
import com.voting.votingApp.model.PollOption;
import com.voting.votingApp.model.User;
import com.voting.votingApp.repository.PollRepository;
import com.voting.votingApp.repository.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PollService {

    private final PollRepository pollRepository;
    private final UserRepository userRepository;

    public PollService(PollRepository pollRepository, UserRepository userRepository) {
        this.pollRepository = pollRepository;
        this.userRepository = userRepository;
    }

    @CacheEvict(value = "polls", allEntries = true)
    @Transactional
    public PollResponse createPoll(PollRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new BadRequestException("End time must be after start time");
        }

        Poll poll = new Poll();
        poll.setQuestion(request.getQuestion());
        poll.setDescription(request.getDescription());
        poll.setCreatedBy(user);
        poll.setStartTime(request.getStartTime());
        poll.setEndTime(request.getEndTime());
        poll.setActive(true);
        poll.setCreatedAt(LocalDateTime.now());

        // Create options
        for (String optionText : request.getOptions()) {
            PollOption option = new PollOption();
            option.setOptionText(optionText);
            option.setVoteCount(0);
            option.setPoll(poll);
            poll.getOptions().add(option);
        }

        Poll saved = pollRepository.save(poll);
        return mapToResponse(saved);
    }

    @Cacheable(value = "polls", key = "'all'")
    public List<PollResponse> getAllPolls() {
        return pollRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "polls", key = "#id")
    public PollResponse getPollById(Long id) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poll", "id", id));
        return mapToResponse(poll);
    }

    @CacheEvict(value = "polls", allEntries = true)
    @Transactional
    public PollResponse updatePoll(Long id, PollRequest request) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poll", "id", id));

        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new BadRequestException("End time must be after start time");
        }

        poll.setQuestion(request.getQuestion());
        poll.setDescription(request.getDescription());
        poll.setStartTime(request.getStartTime());
        poll.setEndTime(request.getEndTime());

        // Clear existing options and add new ones
        poll.getOptions().clear();
        for (String optionText : request.getOptions()) {
            PollOption option = new PollOption();
            option.setOptionText(optionText);
            option.setVoteCount(0);
            option.setPoll(poll);
            poll.getOptions().add(option);
        }

        Poll updated = pollRepository.save(poll);
        return mapToResponse(updated);
    }

    @CacheEvict(value = "polls", allEntries = true)
    @Transactional
    public void deletePoll(Long id) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poll", "id", id));
        pollRepository.delete(poll);
    }

    public PollResponse getPollResults(Long id) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poll", "id", id));
        return mapToResponse(poll);
    }

    private PollResponse mapToResponse(Poll poll) {
        PollResponse response = new PollResponse();
        response.setId(poll.getId());
        response.setQuestion(poll.getQuestion());
        response.setDescription(poll.getDescription());
        response.setCreatedBy(poll.getCreatedBy().getUsername());
        response.setStartTime(poll.getStartTime());
        response.setEndTime(poll.getEndTime());
        response.setActive(poll.isActive());
        response.setCreatedAt(poll.getCreatedAt());

        List<PollResponse.OptionResponse> options = poll.getOptions().stream()
                .map(opt -> new PollResponse.OptionResponse(
                        opt.getId(), opt.getOptionText(), opt.getVoteCount()
                ))
                .collect(Collectors.toList());
        response.setOptions(options);

        return response;
    }
}
