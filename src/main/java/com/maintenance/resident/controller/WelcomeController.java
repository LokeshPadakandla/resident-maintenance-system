
package com.maintenance.resident.controller;

import com.maintenance.resident.entity.Complaint;
import com.maintenance.resident.entity.ComplaintStatus;
import com.maintenance.resident.entity.ComplaintCategory;
import com.maintenance.resident.service.ComplaintService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import org.springframework.data.domain.Page;

import jakarta.validation.Valid;

import java.util.List;
import java.security.Principal;

@RestController
public class WelcomeController {

    private final ComplaintService complaintService;

    // Constructor injection
    public WelcomeController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @GetMapping("/hello")
    public String Welcome() {
        return "Welcome to Resident Maintenance System!";
    }

    @GetMapping("/complaints")
    public List<Complaint> getcomplaints() {
        return complaintService.getAllComplaints();
    }

    @PostMapping("/complaints")
    public Complaint addComplaint(
            @Valid @RequestBody Complaint complaint,
            Principal principal) {

        return complaintService.addComplaint(
                complaint, principal.getName());
    }

    @GetMapping("/complaints/{id}")
    public Complaint getComplaintById(@PathVariable Long id) {
        return complaintService.getComplaintById(id);
    }

    @PatchMapping("/complaints/{id}/status")
    public Complaint updateComplaintStatus(
            @PathVariable Long id,
            @RequestBody Complaint complaint,
            Principal principal) {

        return complaintService.updateComplaintStatus(
                id,
                complaint.getStatus(),
                principal.getName()
        );
    }

    @DeleteMapping("/complaints/{id}")
    public void deleteComplaint(@PathVariable long id) {
        complaintService.deleteComplaint(id);
    }

    @PutMapping("/complaints/{id}")
    public Complaint updateComplaint(
            @PathVariable Long id,
            @RequestBody Complaint complaint) {

        return complaintService.updateComplaint(id, complaint);
    }

    @GetMapping("/complaints/status/{status}")
    public List<Complaint> getComplaintsByStatus(
            @PathVariable ComplaintStatus status) {

        return complaintService.getComplaintsByStatus(status);
    }

    @GetMapping("/complaints/category/{category}")
    public List<Complaint> getComplaintsByCategory(
            @PathVariable ComplaintCategory category) {

        return complaintService.getComplaintsByCategory(category);
    }

    // Search complaints by title or description
    @GetMapping("/complaints/search")
    public List<Complaint> searchComplaints(
            @RequestParam String keyword) {

        return complaintService.searchComplaints(keyword);
    }

    @GetMapping("/complaints/page")
    public Page<Complaint> getAllComplaints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return complaintService.getAllComplaints(page, size);
    }

    @PutMapping("/complaints/{complaintId}/assign/{technicianId}")
    public Complaint assignTechnician(
            @PathVariable Long complaintId,
            @PathVariable Long technicianId) {

        return complaintService.assignTechnician(
                complaintId, technicianId
        );
    }

    @GetMapping("/complaints/assigned-to-me")
    public List<Complaint> getAssignedComplaints(Principal principal) {
        return complaintService.getAssignedComplaints(
                principal.getName()
        );
    }

    @GetMapping("/complaints/my-complaints")
    public List<Complaint> getMyComplaints(Principal principal) {
        return complaintService.getResidentComplaints(
                principal.getName());
    }

    // Upload complaint image
    @PostMapping(
            value = "/complaints/{id}/image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Complaint uploadComplaintImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            Principal principal) {

        return complaintService.uploadComplaintImage(
                id,
                file,
                principal.getName()
        );
    }
}
