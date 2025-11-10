package com.rbd.advancedsecurity.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Base auditable entity providing common audit fields for all domain entities.
 * This class follows the DRY principle by centralizing common audit functionality.
 *
 * @author Your Name
 * @version 1.0
 * @since 1.0
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@JsonIgnoreProperties(value = {"createdAt","createdBy","updatedAt","updatedBy"})
public abstract class BaseAuditableEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "reference_id", nullable = false, unique = true, updatable = false, length = 36)
    private String referenceId;

    @NotNull(message = "Created by cannot be null")
    @CreatedBy
    @Column(name = "created_by", nullable = false, updatable = false)
    private String createdBy; // Changed from Long to String

    @LastModifiedBy
    @Column(name = "updated_by")
    private String updatedBy; // Changed from Long to String

    @NotNull(message = "Created date cannot be null")
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @NotNull(message = "Updated date cannot be null")
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version")
    private Long version;

    // Default constructor
    protected BaseAuditableEntity() {
        this.referenceId = UUID.randomUUID().toString();
    }

    // Constructor with createdBy
    protected BaseAuditableEntity(String createdBy) { // Changed parameter type to String
        this();
        this.createdBy = createdBy;
    }

    // Setters (protected to control access)
    protected void setCreatedBy(String createdBy) { // Changed parameter type to String
        this.createdBy = createdBy;
    }

    public void setUpdatedBy(String updatedBy) { // Changed parameter type to String
        this.updatedBy = updatedBy;
    }

    // Business methods
    public boolean isNew() {
        return this.id == null;
    }

    public boolean isPersisted() {
        return this.id != null;
    }

    // Override equals and hashCode properly for JPA entities
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        BaseAuditableEntity that = (BaseAuditableEntity) obj;
        return Objects.equals(referenceId, that.referenceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(referenceId);
    }

    @Override
    public String toString() {
        return String.format("%s{id=%d, referenceId='%s', createdAt=%s}",
                getClass().getSimpleName(), id, referenceId, createdAt);
    }

    // Hook methods for subclasses
    @PrePersist
    protected void prePersist() {
    }

    @PreUpdate
    protected void preUpdate() {
        // Hook for subclasses to override if needed
    }
}