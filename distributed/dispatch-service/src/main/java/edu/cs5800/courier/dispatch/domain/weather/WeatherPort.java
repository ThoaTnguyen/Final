package edu.cs5800.courier.dispatch.domain.weather;

/** Port the dispatch domain calls. HTTP details stay in the adapter. */
public interface WeatherPort {
    WeatherSnapshot current(double latitude, double longitude);
}
