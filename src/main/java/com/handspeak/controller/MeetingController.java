package com.handspeak.controller;

import com.handspeak.entity.Meeting;
import com.handspeak.entity.User;
import com.handspeak.service.MeetingService;
import com.handspeak.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/meetings")
public class MeetingController {
    private final MeetingService meetingService;
    private final UserService userService;

    public MeetingController(MeetingService meetingService, UserService userService) {
        this.meetingService = meetingService;
        this.userService = userService;
    }

    @PostMapping("/create")
    public String createMeeting(Principal principal, Model model) {
        Meeting meeting = meetingService.createMeeting(principal.getName());
        model.addAttribute("meeting", meeting);
        model.addAttribute("title", "Create Meeting - SignBridge");
        model.addAttribute("view", "meetings/create");
        return "base";
    }

    @GetMapping("/create")
    public String createMeetingGet() {
        return "redirect:/dashboard";
    }

    @GetMapping("/join")
    public String joinForm(Model model) {
        model.addAttribute("title", "Join Meeting - SignBridge");
        model.addAttribute("view", "meetings/join");
        return "base";
    }

    @PostMapping("/join")
    public String processJoin(Principal principal,
                              @RequestParam("meeting_id") String meetingId,
                              @RequestParam("password") String password,
                              Model model) {
        User user = userService.findByUsername(principal.getName()).orElseThrow();
        Optional<Meeting> optMeeting = meetingService.joinMeeting(meetingId, password, user);
        
        if (optMeeting.isPresent()) {
            return "redirect:/meetings/room/" + meetingId;
        } else {
            model.addAttribute("error", "Invalid Meeting ID or Password");
            model.addAttribute("title", "Join Meeting - SignBridge");
            model.addAttribute("view", "meetings/join");
            return "base";
        }
    }

    @GetMapping("/room/{meetingId}")
    public String meetingRoom(Principal principal,
                              @PathVariable("meetingId") String meetingId,
                              Model model) {
        User user = userService.findByUsername(principal.getName()).orElseThrow();
        Optional<Meeting> optMeeting = meetingService.getMeetingById(meetingId);
        
        if (optMeeting.isEmpty()) {
            return "redirect:/dashboard";
        }
        
        Meeting meeting = optMeeting.get();
        meetingService.addParticipantIfMissing(meeting, user);
        
        model.addAttribute("meeting", meeting);
        model.addAttribute("meeting_id", meetingId);
        model.addAttribute("useMediaPipe", true);
        model.addAttribute("title", "Meeting Room - SignBridge");
        model.addAttribute("view", "meetings/room");
        return "base";
    }

    @GetMapping("/history")
    public String meetingHistory(Principal principal, Model model) {
        User user = userService.findByUsername(principal.getName()).orElseThrow();
        List<Meeting> createdMeetings = meetingService.getCreatedMeetings(user);
        List<Meeting> joinedMeetings = meetingService.getJoinedMeetings(user);
        
        model.addAttribute("created_meetings", createdMeetings);
        model.addAttribute("joined_meetings", joinedMeetings);
        model.addAttribute("title", "Meeting History - SignBridge");
        model.addAttribute("view", "meetings/history");
        return "base";
    }
}
