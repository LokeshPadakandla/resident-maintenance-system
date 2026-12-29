

package com.maintenance.resident.service;

import com.maintenance.resident.entity.Complaint;
import com.maintenance.resident.entity.ComplaintStatus;
import com.maintenance.resident.entity.ComplaintCategory;
import com.maintenance.resident.entity.User;
import com.maintenance.resident.entity.UserRole;

import com.maintenance.resident.repository.ComplaintRepository;
import com.maintenance.resident.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import java.io.IOException;
import java.util.List;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    // Constructor injection
    public ComplaintService(
            ComplaintRepository complaintRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService) {

        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    // Get all complaints
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    // Get complaint by ID
    public Complaint getComplaintById(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint not found!"
                ));
    }

    // Add new complaint
    public Complaint addComplaint(Complaint complaint, String email) {

        User resident = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found!"));

        complaint.setResident(resident);

        return complaintRepository.save(complaint);
    }

    // Upload image for a complaint
    public Complaint uploadComplaintImage(
            Long complaintId,
            MultipartFile file,
            String email) {

        System.out.println("IMAGE UPLOAD METHOD CALLED");

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint not found!"
                ));

        System.out.println("Logged-in email: " + email);

        if (complaint.getResident() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Complaint has no resident!"
            );
        }

        System.out.println("Complaint resident email: "
                + complaint.getResident().getEmail());

        if (!complaint.getResident().getEmail().equals(email)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can upload images only to your own complaints!"
            );
        }

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select an image!"
            );
        }

        try {
            String imageName = fileStorageService.saveFile(file);

            complaint.setImageName(imageName);

            return complaintRepository.save(complaint);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Image upload failed!"
            );
        }
    }

    // Update complaint status with workflow validation
    public Complaint updateComplaintStatus(
            Long id,
            ComplaintStatus status,
            String email) {

        System.out.println("Status update method called");

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint with id: " + id + " not found!"
                ));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found!"
                ));

        System.out.println("Logged in user role: " + user.getRole());

        // Technician can update only assigned complaints
        if (user.getRole() == UserRole.TECHNICIAN) {

            if (complaint.getTechnician() == null ||
                    !complaint.getTechnician().getId().equals(user.getId())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "This complaint is not assigned to you!"
                );
            }
        }

        // Validate status transitions
        if (status == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status cannot be null!"
            );
        }

        if (complaint.getStatus() == ComplaintStatus.PENDING) {

            if (status != ComplaintStatus.IN_PROGRESS) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Pending complaint can only move to IN_PROGRESS!"
                );
            }
        }

        if (complaint.getStatus() == ComplaintStatus.IN_PROGRESS) {

            if (status != ComplaintStatus.RESOLVED) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "In-progress complaint can only move to RESOLVED!"
                );
            }
        }

        if (complaint.getStatus() == ComplaintStatus.RESOLVED) {

            if (status != ComplaintStatus.CLOSED) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Resolved complaint can only move to CLOSED!"
                );
            }
        }

        if (complaint.getStatus() == ComplaintStatus.CLOSED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Closed complaint cannot be reopened!"
            );
        }

        complaint.setStatus(status);

        return complaintRepository.save(complaint);
    }

    // Delete complaint
    public void deleteComplaint(Long id) {

        if (!complaintRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Complaint with id: " + id + " not found!"
            );
        }

        complaintRepository.deleteById(id);
    }

    // Update complaint details
    public Complaint updateComplaint(
            Long id,
            Complaint updatedComplaint) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint not found!"
                ));

        complaint.setTitle(updatedComplaint.getTitle());
        complaint.setDescription(updatedComplaint.getDescription());
        complaint.setPriority(updatedComplaint.getPriority());
        complaint.setCategory(updatedComplaint.getCategory());

        return complaintRepository.save(complaint);
    }

    // Get complaints by status
    public List<Complaint> getComplaintsByStatus(ComplaintStatus status) {
        return complaintRepository.findByStatus(status);
    }

    // Get complaints by category
    public List<Complaint> getComplaintsByCategory(
            ComplaintCategory category) {

        return complaintRepository.findByCategory(category);
    }

    // Search complaints by title or description
    public List<Complaint> searchComplaints(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search keyword cannot be empty!"
            );
        }

        return complaintRepository
                .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        keyword.trim(),
                        keyword.trim()
                );
    }

    // Pagination
    public Page<Complaint> getAllComplaints(int page, int size) {

        if (page < 0 || size <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be 0 or greater and size must be greater than 0!"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        return complaintRepository.findAll(pageable);
    }

    // Get assigned complaints
    public List<Complaint> getAssignedComplaints(String email) {
        return complaintRepository.findByTechnician_Email(email);
    }

    // Get resident complaints
    public List<Complaint> getResidentComplaints(String email) {
        return complaintRepository.findByResident_Email(email);
    }

    // Assign complaint to technician
    public Complaint assignTechnician(
            Long complaintId,
            Long technicianId) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint not found!"
                ));

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Technician not found!"
                ));

        if (technician.getRole() != UserRole.TECHNICIAN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected user is not a technician!"
            );
        }

        complaint.setTechnician(technician);

        return complaintRepository.save(complaint);
    }
}
