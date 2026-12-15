
package com.example.trailtales.models;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class WaymarkerForm {

    @NotEmpty(message = "waymarker name is required")
    @Size(max = 150, message = "waymarker name cant be longer than 150 chars")
    private String name;

    private String description;

    @NotEmpty(message = "Adult description is required.")
    private String adultDescription;

    @NotEmpty(message = "access code is required")
    @Size(max = 20, message = "access code cant be longer than 20 chars")
    private String accessCode;

    @NotNull(message = "latitude is required")
    @DecimalMin(value = "-90.0", message = "latitude must be at min -90")
    @DecimalMax(value = "90.0", message = "latitude must be at max 90")
    private Double latitude;

    @NotNull(message = "longitude is required")
    @DecimalMin(value = "-180.0", message = "longitude must be at min -180")
    @DecimalMax(value = "180.0", message = "longitude must be at max 180")
    private Double longitude;

    @Size(max = 255, message = "image path must not be longer than 255 chars")
    private String imagePath;

    @NotNull(message = "select a Location please")
    private Integer locationId;

}
