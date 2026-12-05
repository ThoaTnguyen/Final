package edu.cs5800.courier.order.domain;

import java.time.Instant;

/**
 * Builder: required order fields are set fluently and rejected in {@link Builder#build()}
 * before a {@link DeliveryOrder} can exist.
 */
public final class DeliveryOrder {

    private final String id;
    private final String customerName;
    private final String restaurant;
    private final double dropoffLatitude;
    private final double dropoffLongitude;
    private final int itemCount;
    private final Priority priority;
    private final Instant placedAt;
    private OrderStatus status;
    private String courierId;
    private String courierName;

    private DeliveryOrder(
            String id,
            String customerName,
            String restaurant,
            double dropoffLatitude,
            double dropoffLongitude,
            int itemCount,
            Priority priority,
            Instant placedAt
    ) {
        this.id = id;
        this.customerName = customerName;
        this.restaurant = restaurant;
        this.dropoffLatitude = dropoffLatitude;
        this.dropoffLongitude = dropoffLongitude;
        this.itemCount = itemCount;
        this.priority = priority;
        this.placedAt = placedAt;
        this.status = OrderStatus.PLACED;
    }

    public static Builder builder() {
        return new Builder();
    }

    public void assign(String courierId, String courierName) {
        this.status = OrderStatus.ASSIGNED;
        this.courierId = courierId;
        this.courierName = courierName;
    }

    public String id() {
        return id;
    }

    public String customerName() {
        return customerName;
    }

    public String restaurant() {
        return restaurant;
    }

    public double dropoffLatitude() {
        return dropoffLatitude;
    }

    public double dropoffLongitude() {
        return dropoffLongitude;
    }

    public int itemCount() {
        return itemCount;
    }

    public Priority priority() {
        return priority;
    }

    public Instant placedAt() {
        return placedAt;
    }

    public OrderStatus status() {
        return status;
    }

    public String courierId() {
        return courierId;
    }

    public String courierName() {
        return courierName;
    }

    public static final class Builder {
        private String customerName;
        private String restaurant;
        private Double dropoffLatitude;
        private Double dropoffLongitude;
        private Integer itemCount;
        private Priority priority = Priority.WEATHER;
        private Instant placedAt = Instant.now();

        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public Builder restaurant(String restaurant) {
            this.restaurant = restaurant;
            return this;
        }

        public Builder dropoffLatitude(double dropoffLatitude) {
            this.dropoffLatitude = dropoffLatitude;
            return this;
        }

        public Builder dropoffLongitude(double dropoffLongitude) {
            this.dropoffLongitude = dropoffLongitude;
            return this;
        }

        public Builder itemCount(int itemCount) {
            this.itemCount = itemCount;
            return this;
        }

        public Builder priority(Priority priority) {
            this.priority = priority == null ? Priority.WEATHER : priority;
            return this;
        }

        public Builder placedAt(Instant placedAt) {
            this.placedAt = placedAt;
            return this;
        }

        public DeliveryOrder build() {
            if (customerName == null || customerName.isBlank()) {
                throw new OrderException(400, "Customer name is required");
            }
            if (restaurant == null || restaurant.isBlank()) {
                throw new OrderException(400, "Restaurant is required");
            }
            if (dropoffLatitude == null || dropoffLongitude == null) {
                throw new OrderException(400, "Dropoff coordinates are required");
            }
            if (dropoffLatitude < -90 || dropoffLatitude > 90 || dropoffLongitude < -180 || dropoffLongitude > 180) {
                throw new OrderException(400, "Dropoff coordinates are not on Earth");
            }
            if (itemCount == null || itemCount < 1) {
                throw new OrderException(400, "Item count must be at least 1");
            }
            return new DeliveryOrder(
                    OrderIds.INSTANCE.next(),
                    customerName.trim(),
                    restaurant.trim(),
                    dropoffLatitude,
                    dropoffLongitude,
                    itemCount,
                    priority,
                    placedAt);
        }
    }
}
