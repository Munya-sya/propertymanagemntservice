package com.property.management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for Property
 * Used for API requests and responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertyDTO {

    private Long id;

    @NotBlank(message = "Property name is required")
    private String name;

    @NotBlank(message = "Property address is required")
    private String address;

    @NotNull(message = "Number of units is required")
    @Positive(message = "Number of units must be positive")
    private Integer units;

    private String createdAt;
    private String updatedAt;
}
