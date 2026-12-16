
package com.example.trailtales.models;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class WaymarkerForm {

    @NotEmpty(message = "Waymarker name is required.")
    @Size(max = 150, message = "Waymarker name must not exceed 150 characters.")
    private String name;

    private String description;

    @NotEmpty(message = "Adult description is required.")
    private String adultDescription;

    @NotEmpty(message = "Access code is required.")
    @Size(max = 20, message = "Access code must not exceed 20 characters.")
    private String accessCode;

    @NotNull(message = "Latitude is required.")
    @DecimalMin(value = "-90.0", message = "Latitude must be at least -90.")
    @DecimalMax(value = "90.0", message = "Latitude must not exceed 90.")
    private Double latitude;

    @NotNull(message = "Longitude is required.")
    @DecimalMin(value = "-180.0", message = "Longitude must be at least -180.")
    @DecimalMax(value = "180.0", message = "Longitude must not exceed 180.")
    private Double longitude;

    @Size(max = 255, message = "Image path must not exceed 255 characters.")
    private String imagePath;

    @NotNull(message = "Please select a Location.")
    private Integer locationId;

}
