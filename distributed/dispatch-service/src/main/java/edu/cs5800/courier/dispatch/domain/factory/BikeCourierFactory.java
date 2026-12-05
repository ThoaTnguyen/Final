package edu.cs5800.courier.dispatch.domain.factory;

import edu.cs5800.courier.dispatch.domain.Courier;
import edu.cs5800.courier.dispatch.domain.VehicleType;

public final class BikeCourierFactory extends CourierFactory {

    @Override
    protected Courier create(String id, String name) {
        return new Courier(id, name, VehicleType.BIKE);
    }
}
