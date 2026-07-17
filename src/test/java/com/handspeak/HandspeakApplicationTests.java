package com.handspeak;

import com.handspeak.dto.UserRegistrationDto;
import com.handspeak.entity.User;
import com.handspeak.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HandspeakApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Test
    @WithMockUser(username = "testuser")
    void testCreateMeetingView() throws Exception {
        // Pre-create the testuser in database since meeting creator FK is required
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUsername("testuser");
        dto.setEmail("testuser@handspeak.com");
        dto.setPassword("password123");
        dto.setFullName("Test User");
        userService.registerUser(dto);

        // Perform POST to create meeting and render view
        mockMvc.perform(post("/meetings/create").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("base"))
                .andExpect(model().attributeExists("meeting"))
                .andExpect(model().attribute("view", "meetings/create"));
    }
}
