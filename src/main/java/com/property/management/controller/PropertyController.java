package com.property.management.controller;

import com.property.management.dto.PropertyDTO;
import com.property.management.service.PropertyService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Property CRUD operations
 * All endpoints require authentication via JWT token
 * Data is encrypted at rest and transmitted over HTTPS
 */
@RestController
@RequestMapping("/api/properties")
@PreAuthorize("isAuthenticated()")
public class PropertyController {

    private static final Logger logger = LoggerFactory.getLogger(PropertyController.class);

    @Autowired
    private PropertyService propertyService;

    /**
     * Create a new property
     *
     * @param propertyDTO the property data
     * @return created property with HTTP 201 status
     */
    @PostMapping
    public ResponseEntity<PropertyDTO> createProperty(@Valid @RequestBody PropertyDTO propertyDTO) {
        logger.info("Request to create property: {}", propertyDTO.getName());
        PropertyDTO createdProperty = propertyService.createProperty(propertyDTO);
        return new ResponseEntity<>(createdProperty, HttpStatus.CREATED);
    }

    /**
     * Get property by ID
     *
     * @param id the property ID
     * @return property data with HTTP 200 status
     */
    @GetMapping("/{id}")
    public ResponseEntity<PropertyDTO> getPropertyById(@PathVariable Long id) {
        logger.info("Request to get property with ID: {}", id);
        PropertyDTO property = propertyService.getPropertyById(id);
        return ResponseEntity.ok(property);
    }

    /**
     * Get all properties for the current user
     *
     * @return list of properties with HTTP 200 status
     */
    @GetMapping
    public ResponseEntity<List<PropertyDTO>> getAllProperties() {
        logger.info("Request to get all properties");
        List<PropertyDTO> properties = propertyService.getAllProperties();
        return ResponseEntity.ok(properties);
    }

    /**
     * Update an existing property
     *
     * @param id the property ID
     * @param propertyDTO updated property data
     * @return updated property with HTTP 200 status
     */
    @PutMapping("/{id}")
    public ResponseEntity<PropertyDTO> updateProperty(
            @PathVariable Long id,
            @Valid @RequestBody PropertyDTO propertyDTO) {
        logger.info("Request to update property with ID: {}", id);
        PropertyDTO updatedProperty = propertyService.updateProperty(id, propertyDTO);
        return ResponseEntity.ok(updatedProperty);
    }

    /**
     * Delete a property
     *
     * @param id the property ID
     * @return HTTP 204 No Content status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProperty(@PathVariable Long id) {
        logger.info("Request to delete property with ID: {}", id);
        propertyService.deleteProperty(id);
        return ResponseEntity.noContent().build();
    }
}
