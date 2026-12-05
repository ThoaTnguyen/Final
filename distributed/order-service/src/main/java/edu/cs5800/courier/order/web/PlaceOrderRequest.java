package edu.cs5800.courier.order.web;

import edu.cs5800.courier.order.domain.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PlaceOrderRequest(
        @NotBlank String customerName,
        @NotBlank String restaurant,
        @NotNull Double dropoffLatitude,
        @NotNull Double dropoffLongitude,
        @NotNull Integer itemCount,
        Priority priority
) {
}
