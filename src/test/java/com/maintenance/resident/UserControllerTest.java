
package com.maintenance.resident;

import com.maintenance.resident.controller.UserController;
import com.maintenance.resident.dto.LoginRequestDTO;
import com.maintenance.resident.dto.LoginResponseDTO;
import com.maintenance.resident.dto.UserResponseDTO;
import com.maintenance.resident.entity.User;
import com.maintenance.resident.service.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    // Test 1: Successful Registration
    @Test
    void testRegisterUser() throws Exception {

        UserResponseDTO response =
                new UserResponseDTO(1L, "Lokesh",
                        "lokesh@gmail.com", "RESIDENT");

        when(userService.registerUser(any(User.class)))
                .thenReturn(response);

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Lokesh",
                                    "email": "lokesh@gmail.com",
                                    "password": "password123",
                                    "role": "RESIDENT"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Lokesh"))
                .andExpect(jsonPath("$.email")
                        .value("lokesh@gmail.com"));
    }

    // Test 2: Successful Login
    @Test
    void testLoginUser() throws Exception {

        LoginResponseDTO response =
                new LoginResponseDTO(
                        1L,
                        "Lokesh",
                        "lokesh@gmail.com",
                        "RESIDENT",
                        "dummy-jwt-token"
                );

        when(userService.loginUser(
                eq("lokesh@gmail.com"),
                eq("password123")))
                .thenReturn(response);

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "lokesh@gmail.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lokesh"))
                .andExpect(jsonPath("$.email")
                        .value("lokesh@gmail.com"))
                .andExpect(jsonPath("$.token")
                        .value("dummy-jwt-token"));
    }

    // Test 3: Get All Users
    @Test
    void testGetAllUsers() throws Exception {

        List<UserResponseDTO> users = List.of(
                new UserResponseDTO(
                        1L, "Lokesh",
                        "lokesh@gmail.com", "RESIDENT"),
                new UserResponseDTO(
                        2L, "Technician",
                        "tech@gmail.com", "TECHNICIAN")
        );

        when(userService.getAllUsers()).thenReturn(users);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Lokesh"))
                .andExpect(jsonPath("$[1].name")
                        .value("Technician"));
    }

    // Test 4: Get Technicians
    @Test
    void testGetTechnicians() throws Exception {

        List<UserResponseDTO> technicians = List.of(
                new UserResponseDTO(
                        2L, "Technician",
                        "tech@gmail.com", "TECHNICIAN")
        );

        when(userService.getTechnicians())
                .thenReturn(technicians);

        mockMvc.perform(get("/users/technicians"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].role")
                        .value("TECHNICIAN"));
    }

    // Test 5: Invalid Login Email
    @Test
    void testLoginWithInvalidEmail() throws Exception {

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "invalid-email",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
