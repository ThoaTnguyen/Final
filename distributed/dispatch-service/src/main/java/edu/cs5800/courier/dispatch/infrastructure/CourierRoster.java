package edu.cs5800.courier.dispatch.infrastructure;

import edu.cs5800.courier.dispatch.domain.Courier;
import edu.cs5800.courier.dispatch.domain.factory.BikeCourierFactory;
import edu.cs5800.courier.dispatch.domain.factory.CarCourierFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class CourierRoster {

    private final Map<String, Courier> couriers = new LinkedHashMap<>();

    public CourierRoster() {
        seed();
    }

    public List<Courier> available() {
        return couriers.values().stream().filter(courier -> courier.onShift() && courier.load() < 3).toList();
    }

    public void reset() {
        couriers.clear();
        seed();
    }

    private void seed() {
        BikeCourierFactory bikes = new BikeCourierFactory();
        CarCourierFactory cars = new CarCourierFactory();
        add(bikes.hire("bike-amy", "Amy"));
        Courier ben = bikes.hire("bike-ben", "Ben");
        ben.incrementLoad();
        add(ben);
        add(cars.hire("car-cy", "Cy"));
        Courier dee = cars.hire("car-dee", "Dee");
        dee.incrementLoad();
        dee.incrementLoad();
        add(dee);
    }

    private void add(Courier courier) {
        couriers.put(courier.id(), courier);
    }
}
