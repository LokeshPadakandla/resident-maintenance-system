
package com.maintenance.resident;

import com.maintenance.resident.entity.Complaint;
import com.maintenance.resident.entity.ComplaintStatus;
import com.maintenance.resident.service.ComplaintService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ComplaintControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ComplaintService complaintService;

    @Test
    void getAllComplaintsTest() throws Exception {

        when(complaintService.getAllComplaints())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/complaints"))
                .andExpect(status().isOk());

        verify(complaintService).getAllComplaints();
    }

    @Test
    void getComplaintByIdTest() throws Exception {

        mockMvc.perform(get("/complaints/1"))
                .andExpect(status().isOk());

        verify(complaintService).getComplaintById(1L);
    }

    @Test
    void addComplaintTest() throws Exception {

        mockMvc.perform(post("/complaints")
                        .principal(() -> "resident@test.com")
                        .contentType("application/json")
                        .content("""
                                {
                                    "title": "Water Leakage",
                                    "description": "Water leaking in kitchen"
                                }
                                """))
                .andExpect(status().isOk());

        verify(complaintService).addComplaint(
                any(Complaint.class),
                eq("resident@test.com")
        );
    }

    @Test
    void updateComplaintStatusTest() throws Exception {

        mockMvc.perform(patch("/complaints/1/status")
                        .principal(() -> "technician@test.com")
                        .contentType("application/json")
                        .content("""
                                {
                                    "status": "IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isOk());

        verify(complaintService).updateComplaintStatus(
                1L,
                ComplaintStatus.IN_PROGRESS,
                "technician@test.com"
        );
    }

    @Test
    void deleteComplaintTest() throws Exception {

        mockMvc.perform(delete("/complaints/1"))
                .andExpect(status().isOk());

        verify(complaintService).deleteComplaint(1L);
    }
}
