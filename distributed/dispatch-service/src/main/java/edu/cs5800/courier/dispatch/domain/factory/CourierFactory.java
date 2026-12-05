package edu.cs5800.courier.dispatch.domain.factory;

import edu.cs5800.courier.dispatch.domain.Courier;
import edu.cs5800.courier.dispatch.domain.DispatchException;

/**
 * Factory Method: {@link #hire(String, String)} is the same for every vehicle.
 * {@link #create(String, String)} is the hook each subclass implements.
 */
public abstract class CourierFactory {

    public final Courier hire(String id, String name) {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new DispatchException("Courier id and name are required");
        }
        Courier courier = create(id, name);
        courier.markOnShift();
        return courier;
    }

    protected abstract Courier create(String id, String name);
}
