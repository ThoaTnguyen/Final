package edu.cs5800.courier.dispatch.domain.factory;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CourierFactoryTest {

    @Test
    void hireMarksTheCourierOnShiftAndLetsTheSubclassPickTheVehicle() {
        assertThat(new BikeCourierFactory().hire("b", "Bea").vehicle().name()).isEqualTo("BIKE");
        assertThat(new BikeCourierFactory().hire("b2", "Bea").onShift()).isTrue();
        assertThat(new CarCourierFactory().hire("c", "Cal").vehicle().name()).isEqualTo("CAR");
    }
}
