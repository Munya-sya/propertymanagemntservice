package com.property.management.repository;

import com.property.management.entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Property entity
 * Provides CRUD operations for properties
 */
@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    /**
     * Find all properties owned by a specific user
     *
     * @param ownerId the ID of the owner
     * @return list of properties owned by the user
     */
    List<Property> findByOwnerId(Long ownerId);

    /**
     * Check if a property exists by ID and owner ID
     *
     * @param id the property ID
     * @param ownerId the owner ID
     * @return true if property exists and belongs to owner
     */
    boolean existsByIdAndOwnerId(Long id, Long ownerId);
}
