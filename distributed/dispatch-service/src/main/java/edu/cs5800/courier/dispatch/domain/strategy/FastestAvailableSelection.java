package edu.cs5800.courier.dispatch.domain.strategy;

import edu.cs5800.courier.dispatch.domain.Courier;
import edu.cs5800.courier.dispatch.domain.DispatchException;
import edu.cs5800.courier.dispatch.domain.weather.WeatherSnapshot;

import java.util.List;

public final class FastestAvailableSelection implements CourierSelectionStrategy {

    @Override
    public String name() {
        return "FASTEST";
    }

    @Override
    public Courier select(List<Courier> couriers, WeatherSnapshot weather) {
        return WeatherAwareSelection.lowestLoad(couriers, null)
                .orElseThrow(() -> new DispatchException("No couriers available"));
    }
}
