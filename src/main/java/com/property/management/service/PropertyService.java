package com.property.management.service;

import com.property.management.config.EncryptionConfig;
import com.property.management.dto.PropertyDTO;
import com.property.management.entity.Property;
import com.property.management.entity.User;
import com.property.management.repository.PropertyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for Property operations
 * Handles encryption/decryption of sensitive property data
 */
@Service
@Transactional
public class PropertyService {

    private static final Logger logger = LoggerFactory.getLogger(PropertyService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private EncryptionConfig encryptionConfig;

    /**
     * Create a new property with encrypted data
     *
     * @param propertyDTO the property data
     * @return created property DTO
     */
    public PropertyDTO createProperty(PropertyDTO propertyDTO) {
        User currentUser = getCurrentUser();

        Property property = new Property();
        property.setName(encryptionConfig.encrypt(propertyDTO.getName()));
        property.setAddress(encryptionConfig.encrypt(propertyDTO.getAddress()));
        property.setUnits(propertyDTO.getUnits());
        property.setOwnerId(currentUser.getId());

        Property savedProperty = propertyRepository.save(property);
        logger.info("Created property with ID: {} for user: {}", savedProperty.getId(), currentUser.getUsername());

        return convertToDTO(savedProperty);
    }

    /**
     * Get property by ID
     * Verifies user has access to the property
     *
     * @param id the property ID
     * @return property DTO with decrypted data
     */
    public PropertyDTO getPropertyById(Long id) {
        User currentUser = getCurrentUser();

        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + id));

        // Verify ownership
        if (!property.getOwnerId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Access denied to property with id: " + id);
        }

        return convertToDTO(property);
    }

    /**
     * Get all properties for the current user
     *
     * @return list of property DTOs with decrypted data
     */
    public List<PropertyDTO> getAllProperties() {
        User currentUser = getCurrentUser();

        List<Property> properties = propertyRepository.findByOwnerId(currentUser.getId());
        logger.info("Retrieved {} properties for user: {}", properties.size(), currentUser.getUsername());

        return properties.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update an existing property
     * Verifies user has access to the property
     *
     * @param id the property ID
     * @param propertyDTO updated property data
     * @return updated property DTO
     */
    public PropertyDTO updateProperty(Long id, PropertyDTO propertyDTO) {
        User currentUser = getCurrentUser();

        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + id));

        // Verify ownership
        if (!property.getOwnerId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Access denied to property with id: " + id);
        }

        property.setName(encryptionConfig.encrypt(propertyDTO.getName()));
        property.setAddress(encryptionConfig.encrypt(propertyDTO.getAddress()));
        property.setUnits(propertyDTO.getUnits());

        Property updatedProperty = propertyRepository.save(property);
        logger.info("Updated property with ID: {} for user: {}", updatedProperty.getId(), currentUser.getUsername());

        return convertToDTO(updatedProperty);
    }

    /**
     * Delete a property
     * Verifies user has access to the property
     *
     * @param id the property ID
     */
    public void deleteProperty(Long id) {
        User currentUser = getCurrentUser();

        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + id));

        // Verify ownership
        if (!property.getOwnerId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Access denied to property with id: " + id);
        }

        propertyRepository.delete(property);
        logger.info("Deleted property with ID: {} for user: {}", id, currentUser.getUsername());
    }

    /**
     * Convert Property entity to DTO with decrypted data
     *
     * @param property the property entity
     * @return property DTO
     */
    private PropertyDTO convertToDTO(Property property) {
        PropertyDTO dto = new PropertyDTO();
        dto.setId(property.getId());
        dto.setName(encryptionConfig.decrypt(property.getName()));
        dto.setAddress(encryptionConfig.decrypt(property.getAddress()));
        dto.setUnits(property.getUnits());
        dto.setCreatedAt(property.getCreatedAt().format(DATE_FORMATTER));
        dto.setUpdatedAt(property.getUpdatedAt().format(DATE_FORMATTER));
        return dto;
    }

    /**
     * Get current authenticated user
     *
     * @return current user
     */
    private User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof User) {
            return (User) principal;
        }
        throw new RuntimeException("User not authenticated");
    }
}
