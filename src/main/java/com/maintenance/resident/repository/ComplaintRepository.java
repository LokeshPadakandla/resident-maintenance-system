package com.maintenance.resident.repository;

import com.maintenance.resident.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.maintenance.resident.entity.ComplaintStatus;
import com.maintenance.resident.entity.ComplaintCategory;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByStatus(ComplaintStatus status);
    List<Complaint> findByCategory(ComplaintCategory category);
    List<Complaint> findByTechnician_Email(String email);
    List<Complaint> findByResident_Email(String email);
    List<Complaint> findByTitleContainingIgnoreCase(String title);

    List<Complaint> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String title,
            String description
    );

}
