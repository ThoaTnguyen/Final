package edu.cs5800.courier.order.domain.chain;

import edu.cs5800.courier.order.domain.DeliveryOrder;
import edu.cs5800.courier.order.domain.OrderException;

/** Bounding box for dropoffs. The public weather call is only useful inside the area we deliver. */
public final class ServiceAreaHandler extends OrderHandler {

    private final double minLatitude;
    private final double maxLatitude;
    private final double minLongitude;
    private final double maxLongitude;

    public ServiceAreaHandler(double minLatitude, double maxLatitude, double minLongitude, double maxLongitude) {
        this.minLatitude = minLatitude;
        this.maxLatitude = maxLatitude;
        this.minLongitude = minLongitude;
        this.maxLongitude = maxLongitude;
    }

    @Override
    protected void check(DeliveryOrder order) {
        double lat = order.dropoffLatitude();
        double lon = order.dropoffLongitude();
        boolean inside = lat >= minLatitude && lat <= maxLatitude && lon >= minLongitude && lon <= maxLongitude;
        if (!inside) {
            throw new OrderException(422, "Dropoff is outside the Seattle service area");
        }
    }
}
