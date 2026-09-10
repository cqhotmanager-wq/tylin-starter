package com.chunyuw.eventbus;

import com.chunyuw.eventbus.core.DistributedEventPublisher;
import com.chunyuw.eventbus.core.EventMessage;
import com.chunyuw.eventbus.core.SpringEventBus;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;

class DistributedEventBusTest {

    @Test
    void unifiedPublishDelegatesDistributedEventToConfiguredPublisher() {
        EventMessage<String> event = new EventMessage<>("demo", "payload");
        final EventMessage<?>[] received = new EventMessage<?>[1];
        DistributedEventPublisher distributedPublisher = receivedEvent -> received[0] = receivedEvent;
        ApplicationEventPublisher localPublisher = published -> { };

        new SpringEventBus(localPublisher, List.of(distributedPublisher)).publish(event);

        assertSame(event, received[0]);
    }
}
