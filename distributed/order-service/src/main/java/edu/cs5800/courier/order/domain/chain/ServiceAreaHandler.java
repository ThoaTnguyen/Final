package edu.cs5800.courier.order.domain.chain;

import edu.cs5800.courier.order.domain.DeliveryOrder;
import edu.cs5800.courier.order.domain.OrderException;

/** Seattle bounding box. The public weather call is only useful inside the area we deliver. */
public final class ServiceAreaHandler extends OrderHandler {

    @Override
    protected void check(DeliveryOrder order) {
        double lat = order.dropoffLatitude();
        double lon = order.dropoffLongitude();
        boolean inside = lat >= 47.4 && lat <= 47.8 && lon >= -122.5 && lon <= -122.2;
        if (!inside) {
            throw new OrderException(422, "Dropoff is outside the Seattle service area");
        }
    }
}
