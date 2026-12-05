package edu.cs5800.library.application.command;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommandProcessorTest {

    @Test
    void processorRecordsSuccessAndFailure() {
        CommandProcessor processor = new CommandProcessor();
        String value = processor.execute(new CirculationCommand<>() {
            @Override
            public String name() {
                return "sample";
            }

            @Override
            public String execute() {
                return "ok";
            }
        });
        assertThat(value).isEqualTo("ok");

        assertThatThrownBy(() -> processor.execute(new CirculationCommand<Void>() {
            @Override
            public String name() {
                return "boom";
            }

            @Override
            public Void execute() {
                throw new IllegalStateException("nope");
            }
        })).hasMessage("nope");

        assertThat(processor.history()).containsExactly("sample OK", "boom FAILED: nope");
    }
}
