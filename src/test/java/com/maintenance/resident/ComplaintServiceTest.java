
package com.maintenance.resident;

import com.maintenance.resident.entity.Complaint;
import com.maintenance.resident.entity.ComplaintStatus;
import com.maintenance.resident.entity.User;
import com.maintenance.resident.entity.UserRole;
import com.maintenance.resident.repository.ComplaintRepository;
import com.maintenance.resident.repository.UserRepository;
import com.maintenance.resident.service.ComplaintService;
import com.maintenance.resident.service.FileStorageService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private ComplaintService complaintService;

    // Test 1: Successfully create complaint
    @Test
    void testAddComplaint() {

        User resident = new User();
        resident.setEmail("resident@gmail.com");
        resident.setRole(UserRole.RESIDENT);

        Complaint complaint = new Complaint();

        when(userRepository.findByEmail("resident@gmail.com"))
                .thenReturn(Optional.of(resident));

        when(complaintRepository.save(complaint))
                .thenReturn(complaint);

        Complaint result = complaintService.addComplaint(
                complaint, "resident@gmail.com");

        assertNotNull(result);
        assertEquals(resident, result.getResident());

        verify(complaintRepository).save(complaint);
    }

    // Test 2: Complaint not found
    @Test
    void testGetComplaintByIdNotFound() {

        when(complaintRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> complaintService.getComplaintById(999L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    // Test 3: Successfully update complaint status
    @Test
    void testUpdateComplaintStatusSuccessfully() {

        User admin = new User();
        admin.setEmail("admin@gmail.com");
        admin.setRole(UserRole.ADMIN);

        Complaint complaint = new Complaint();
        complaint.setStatus(ComplaintStatus.PENDING);

        when(complaintRepository.findById(1L))
                .thenReturn(Optional.of(complaint));

        when(userRepository.findByEmail("admin@gmail.com"))
                .thenReturn(Optional.of(admin));

        when(complaintRepository.save(complaint))
                .thenReturn(complaint);

        Complaint result = complaintService.updateComplaintStatus(
                1L,
                ComplaintStatus.IN_PROGRESS,
                "admin@gmail.com"
        );

        assertEquals(ComplaintStatus.IN_PROGRESS, result.getStatus());

        verify(complaintRepository).save(complaint);
    }

    // Test 4: Invalid status transition
    @Test
    void testInvalidStatusTransition() {

        User admin = new User();
        admin.setEmail("admin@gmail.com");
        admin.setRole(UserRole.ADMIN);

        Complaint complaint = new Complaint();
        complaint.setStatus(ComplaintStatus.PENDING);

        when(complaintRepository.findById(1L))
                .thenReturn(Optional.of(complaint));

        when(userRepository.findByEmail("admin@gmail.com"))
                .thenReturn(Optional.of(admin));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> complaintService.updateComplaintStatus(
                        1L,
                        ComplaintStatus.RESOLVED,
                        "admin@gmail.com"
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(complaintRepository, never()).save(any(Complaint.class));
    }

    // Test 5: Empty search keyword
    @Test
    void testSearchComplaintsWithEmptyKeyword() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> complaintService.searchComplaints("")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(complaintRepository, never())
                .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        anyString(), anyString()
                );
    }

    // Test 6: Technician cannot update unassigned complaint
    @Test
    void testTechnicianCannotUpdateUnassignedComplaint() {

        User technician = new User();
        technician.setEmail("technician@gmail.com");
        technician.setRole(UserRole.TECHNICIAN);

        Complaint complaint = new Complaint();
        complaint.setStatus(ComplaintStatus.PENDING);

        when(complaintRepository.findById(1L))
                .thenReturn(Optional.of(complaint));

        when(userRepository.findByEmail("technician@gmail.com"))
                .thenReturn(Optional.of(technician));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> complaintService.updateComplaintStatus(
                        1L,
                        ComplaintStatus.IN_PROGRESS,
                        "technician@gmail.com"
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());

        verify(complaintRepository, never()).save(any(Complaint.class));
    }
    // Test 7: Successfully get all complaints
    @Test
    void testGetAllComplaints() {

        Complaint complaint1 = new Complaint();
        Complaint complaint2 = new Complaint();

        List<Complaint> complaints = List.of(complaint1, complaint2);

        when(complaintRepository.findAll()).thenReturn(complaints);

        List<Complaint> result = complaintService.getAllComplaints();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(complaints, result);

        verify(complaintRepository).findAll();
    }


    // Test 8: Successfully get complaint by ID
    @Test
    void testGetComplaintByIdSuccessfully() {

        Complaint complaint = new Complaint();

        when(complaintRepository.findById(1L))
                .thenReturn(Optional.of(complaint));

        Complaint result = complaintService.getComplaintById(1L);

        assertNotNull(result);
        assertEquals(complaint, result);

        verify(complaintRepository).findById(1L);
    }


}
