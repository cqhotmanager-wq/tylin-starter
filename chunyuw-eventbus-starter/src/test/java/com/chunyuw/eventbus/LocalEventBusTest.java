package com.chunyuw.eventbus;

import com.chunyuw.eventbus.core.EventBus;
import com.chunyuw.eventbus.core.EventMessage;
import com.chunyuw.eventbus.core.SpringEventBus;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.assertSame;

class LocalEventBusTest {

    @Test
    void publishesOnlyToSpringPublisher() {
        EventMessage<String> event = new EventMessage<>("demo", "payload");
        final EventMessage<?>[] received = new EventMessage<?>[1];
        ApplicationEventPublisher publisher = published -> received[0] = (EventMessage<?>) published;
        EventBus eventBus = new SpringEventBus(publisher);

        eventBus.publish(event);

        assertSame(event, received[0]);
    }
}
