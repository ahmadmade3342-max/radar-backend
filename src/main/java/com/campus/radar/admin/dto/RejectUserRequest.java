package com.campus.radar.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectUserRequest(
        @NotBlank
        @Size(max = 500)
        String reason
) {
}
