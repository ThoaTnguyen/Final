package edu.cs5800.courier.dispatch.domain.command;

import edu.cs5800.courier.dispatch.domain.DispatchException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommandProcessorTest {

    @Test
    void aFailedAssignIsRecordedAndTheSameExceptionIsRethrown() {
        CommandProcessor processor = new CommandProcessor();
        assertThat(processor.run(command("assign ord-1 via FASTEST", "done"))).isEqualTo("done");

        DispatchException failure = new DispatchException("No couriers available");
        assertThatThrownBy(() -> processor.run(new DispatchCommand<String>() {
            @Override
            public String name() {
                return "assign ord-2 via WEATHER_AWARE";
            }

            @Override
            public String execute() {
                throw failure;
            }
        })).isSameAs(failure);

        assertThat(processor.history()).containsExactly(
                "assign ord-1 via FASTEST",
                "assign ord-2 via WEATHER_AWARE FAILED: No couriers available");
    }

    private static DispatchCommand<String> command(String name, String result) {
        return new DispatchCommand<>() {
            @Override
            public String name() {
                return name;
            }

            @Override
            public String execute() {
                return result;
            }
        };
    }
}
