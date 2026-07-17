package com.handspeak.service;

import com.handspeak.entity.Meeting;
import com.handspeak.entity.User;
import com.handspeak.repository.MeetingRepository;
import com.handspeak.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class MeetingService {
    private final MeetingRepository meetingRepository;
    private final UserRepository userRepository;
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom random = new SecureRandom();

    public MeetingService(MeetingRepository meetingRepository, UserRepository userRepository) {
        this.meetingRepository = meetingRepository;
        this.userRepository = userRepository;
    }

    public String generatePassword(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }

    public Meeting createMeeting(String username) {
        User creator = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        String meetingId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String password = generatePassword(8);
        Meeting meeting = new Meeting(meetingId, password, creator);
        return meetingRepository.save(meeting);
    }

    public Optional<Meeting> joinMeeting(String meetingId, String password, User user) {
        Optional<Meeting> optMeeting = meetingRepository.findByMeetingIdAndPassword(meetingId, password);
        if (optMeeting.isPresent()) {
            Meeting meeting = optMeeting.get();
            // Re-fetch user in transaction to ensure it is attached
            User attachedUser = userRepository.findById(user.getId()).orElseThrow();
            meeting.getParticipants().add(attachedUser);
            meetingRepository.save(meeting);
            return Optional.of(meeting);
        }
        return Optional.empty();
    }

    public Optional<Meeting> getMeetingById(String meetingId) {
        return meetingRepository.findByMeetingId(meetingId);
    }

    public void addParticipantIfMissing(Meeting meeting, User user) {
        // Re-fetch user in transaction to ensure it is attached
        User attachedUser = userRepository.findById(user.getId()).orElseThrow();
        if (!meeting.getParticipants().contains(attachedUser)) {
            meeting.getParticipants().add(attachedUser);
            meetingRepository.save(meeting);
        }
    }

    public List<Meeting> getCreatedMeetings(User creator) {
        return meetingRepository.findByCreatorOrderByCreatedAtDesc(creator);
    }

    public List<Meeting> getJoinedMeetings(User user) {
        return meetingRepository.findJoinedMeetings(user);
    }
}
