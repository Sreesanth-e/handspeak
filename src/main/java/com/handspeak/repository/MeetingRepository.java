package com.handspeak.repository;

import com.handspeak.entity.Meeting;
import com.handspeak.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MeetingRepository extends JpaRepository<Meeting, Long> {
    Optional<Meeting> findByMeetingId(String meetingId);
    Optional<Meeting> findByMeetingIdAndPassword(String meetingId, String password);
    List<Meeting> findByCreatorOrderByCreatedAtDesc(User creator);

    @Query("SELECT m FROM Meeting m JOIN m.participants p WHERE p = :user ORDER BY m.createdAt DESC")
    List<Meeting> findJoinedMeetings(@Param("user") User user);
}
