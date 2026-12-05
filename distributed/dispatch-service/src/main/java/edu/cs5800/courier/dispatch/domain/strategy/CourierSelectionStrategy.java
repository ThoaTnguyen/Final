package edu.cs5800.courier.dispatch.domain.strategy;

import edu.cs5800.courier.dispatch.domain.Courier;
import edu.cs5800.courier.dispatch.domain.weather.WeatherSnapshot;

import java.util.List;

/** Strategy: how a courier is chosen can change without touching the assignment command. */
public interface CourierSelectionStrategy {
    String name();

    Courier select(List<Courier> couriers, WeatherSnapshot weather);
}
