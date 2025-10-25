package com.property.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Property entity representing a property in the system.
 * Sensitive fields (name, address) are stored encrypted in the database.
 */
@Entity
@Table(name = "properties")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Property name - stored encrypted in database
     */
    @Column(name = "name", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Property name is required")
    private String name;

    /**
     * Property address - stored encrypted in database
     */
    @Column(name = "address", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Property address is required")
    private String address;

    /**
     * Number of units in the property
     */
    @Column(name = "units", nullable = false)
    @NotNull(message = "Number of units is required")
    private Integer units;

    /**
     * Timestamp when the property was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the property was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * User who owns/manages this property
     */
    @Column(name = "owner_id", nullable = false)
    private Long ownerId;
}
