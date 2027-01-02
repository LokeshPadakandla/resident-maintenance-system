
package com.maintenance.resident.controller;

import com.maintenance.resident.entity.Complaint;
import com.maintenance.resident.entity.ComplaintStatus;
import com.maintenance.resident.entity.ComplaintCategory;
import com.maintenance.resident.service.ComplaintService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @GetMapping
    public List<Complaint> getAllComplaints() {
        return complaintService.getAllComplaints();
    }

    @GetMapping("/{id}")
    public Complaint getComplaintById(@PathVariable Long id) {
        return complaintService.getComplaintById(id);
    }

    @PostMapping
    public Complaint addComplaint(
            @RequestBody Complaint complaint,
            Principal principal) {
        return complaintService.addComplaint(
                complaint, principal.getName());
    }

    @PostMapping("/{id}/image")
    public Complaint uploadComplaintImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            Principal principal) {
        return complaintService.uploadComplaintImage(
                id, file, principal.getName());
    }

    @PatchMapping("/{id}/status")
    public Complaint updateComplaintStatus(
            @PathVariable Long id,
            @RequestBody Complaint complaint,
            Principal principal) {
        return complaintService.updateComplaintStatus(
                id, complaint.getStatus(), principal.getName());
    }

    @DeleteMapping("/{id}")
    public void deleteComplaint(@PathVariable Long id) {
        complaintService.deleteComplaint(id);
    }

    @PutMapping("/{id}")
    public Complaint updateComplaint(
            @PathVariable Long id,
            @RequestBody Complaint complaint) {
        return complaintService.updateComplaint(id, complaint);
    }

    @GetMapping("/status/{status}")
    public List<Complaint> getComplaintsByStatus(
            @PathVariable ComplaintStatus status) {
        return complaintService.getComplaintsByStatus(status);
    }

    @GetMapping("/category/{category}")
    public List<Complaint> getComplaintsByCategory(
            @PathVariable ComplaintCategory category) {
        return complaintService.getComplaintsByCategory(category);
    }

    @GetMapping("/search")
    public List<Complaint> searchComplaints(
            @RequestParam String keyword) {
        return complaintService.searchComplaints(keyword);
    }

    @GetMapping("/page")
    public org.springframework.data.domain.Page<Complaint> getAllComplaints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return complaintService.getAllComplaints(page, size);
    }

    @GetMapping("/assigned-to-me")
    public List<Complaint> getAssignedComplaints(Principal principal) {
        return complaintService.getAssignedComplaints(
                principal.getName());
    }

    @GetMapping("/my-complaints")
    public List<Complaint> getResidentComplaints(Principal principal) {
        return complaintService.getResidentComplaints(
                principal.getName());
    }

    @PutMapping("/{id}/assign/{technicianId}")
    public Complaint assignTechnician(
            @PathVariable Long id,
            @PathVariable Long technicianId) {
        return complaintService.assignTechnician(id, technicianId);
    }
}

