package edu.cs5800.courier.dispatch.domain.strategy;

import edu.cs5800.courier.dispatch.domain.Courier;
import edu.cs5800.courier.dispatch.domain.DispatchException;
import edu.cs5800.courier.dispatch.domain.VehicleType;
import edu.cs5800.courier.dispatch.domain.weather.WeatherSnapshot;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class WeatherAwareSelection implements CourierSelectionStrategy {

    @Override
    public String name() {
        return "WEATHER_AWARE";
    }

    @Override
    public Courier select(List<Courier> couriers, WeatherSnapshot weather) {
        VehicleType preferred = weather.severe() ? VehicleType.CAR : VehicleType.BIKE;
        return lowestLoad(couriers, preferred)
                .or(() -> lowestLoad(couriers, null))
                .orElseThrow(() -> new DispatchException("No couriers available"));
    }

    static Optional<Courier> lowestLoad(List<Courier> couriers, VehicleType vehicle) {
        return couriers.stream()
                .filter(Courier::onShift)
                .filter(courier -> vehicle == null || courier.vehicle() == vehicle)
                .min(Comparator.comparingInt(Courier::load).thenComparing(Courier::id));
    }
}
