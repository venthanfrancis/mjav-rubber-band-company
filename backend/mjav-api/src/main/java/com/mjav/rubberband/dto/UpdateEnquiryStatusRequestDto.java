package com.mjav.rubberband.dto;

import com.mjav.rubberband.entity.EnquiryStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateEnquiryStatusRequestDto {

    @NotNull(message = "Status is required")
    private EnquiryStatus status;

    public EnquiryStatus getStatus() {
        return status;
    }

    public void setStatus(EnquiryStatus status) {
        this.status = status;
    }
}