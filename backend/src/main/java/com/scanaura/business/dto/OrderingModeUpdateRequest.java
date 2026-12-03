package com.scanaura.business.dto;

import com.scanaura.common.enums.OrderingMode;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderingModeUpdateRequest {
    @NotNull(message = "Ordering mode is required.")
    private OrderingMode orderingMode;
}
