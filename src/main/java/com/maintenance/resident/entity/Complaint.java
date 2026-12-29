package com.maintenance.resident.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import com.maintenance.resident.entity.ComplaintCategory;
import com.maintenance.resident.entity.User;

import java.time.LocalDateTime;

@Entity
public class Complaint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
    @NotBlank(message = "enter any problem")
    private String title;
    @NotBlank(message = "Description cannot be Empty")
    private String description;
    @Enumerated(EnumType.STRING)
    private Priority priority = Priority.MEDIUM;
    @Enumerated(EnumType.STRING)
    private ComplaintStatus status = ComplaintStatus.PENDING;
    @Enumerated(EnumType.STRING)
    private ComplaintCategory category = ComplaintCategory.OTHER;
    @ManyToOne
    @JoinColumn(name = "technician_id")
    private User technician;
    @ManyToOne
    @JoinColumn(name = "resident_id")
    private User resident;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String imageName;
    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    @PrePersist
    protected void onCreate() {

        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Complaint() {

    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id){
        this.id = id;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public  String getDescription() {
        return  description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public Priority getPriority() {
        return priority;
    }
    public  void setPriority(Priority priority) {
        this.priority = priority;
    }
    public ComplaintStatus getStatus() {
        return  status;
    }
    public void setStatus(ComplaintStatus status) {
        this.status = status;
    }
    public ComplaintCategory getCategory(){
        return  category;
    }
    public void setCategory(ComplaintCategory category) {
        this.category = category;
    }
    public User getTechnician() {
        return technician;
    }

    public void setTechnician(User technician) {
        this.technician = technician;
    }
    public User getResident() {
        return resident;
    }

    public void setResident(User resident) {
        this.resident = resident;
    }

}
