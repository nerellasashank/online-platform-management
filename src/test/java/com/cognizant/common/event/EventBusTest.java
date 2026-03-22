package com.cognizant.common.event;

import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * EventBusTest — Unit tests for EventBus (Singleton + Observer)
 *
 * Tests: subscribe, publish, multiple listeners, wrong event type ignored
 * Type : Pure unit test — no mocks, no DB
 */
@DisplayName("EventBus Tests")
class EventBusTest {

    @BeforeEach
    void setUp() {
        // Clear all subscriptions before each test
        EventBus.getInstance().clearAll();
    }

    @Test
    @DisplayName("Singleton — getInstance() always returns same instance")
    void testSingleton() {
        EventBus bus1 = EventBus.getInstance();
        EventBus bus2 = EventBus.getInstance();
        assertSame(bus1, bus2, "EventBus must be a Singleton");
    }

    @Test
    @DisplayName("subscribe() and publish() — listener receives correct event")
    void testSubscribeAndPublish() {
        List<AppEvent> received = new ArrayList<>();

        EventBus.getInstance().subscribe(
            EventType.ORDER_PLACED,
            event -> received.add(event)
        );

        AppEvent event = new AppEvent(EventType.ORDER_PLACED, 42L);
        EventBus.getInstance().publish(event);

        assertEquals(1, received.size(), "Listener should receive exactly one event");
        assertEquals(EventType.ORDER_PLACED, received.get(0).getType());
        assertEquals(42L, received.get(0).getPayload());
    }

    @Test
    @DisplayName("publish() — listener does NOT receive events of a different type")
    void testListenerIgnoresOtherEventTypes() {
        List<AppEvent> received = new ArrayList<>();

        EventBus.getInstance().subscribe(
            EventType.PAYMENT_DONE,
            event -> received.add(event)
        );

        // Publish ORDER_PLACED — PAYMENT_DONE listener should NOT fire
        EventBus.getInstance().publish(new AppEvent(EventType.ORDER_PLACED, 1L));

        assertEquals(0, received.size(),
            "Listener subscribed to PAYMENT_DONE should not receive ORDER_PLACED");
    }

    @Test
    @DisplayName("Multiple listeners — all receive the same event")
    void testMultipleListeners() {
        List<String> log = new ArrayList<>();

        EventBus.getInstance().subscribe(EventType.ORDER_PLACED,
            e -> log.add("Listener1"));
        EventBus.getInstance().subscribe(EventType.ORDER_PLACED,
            e -> log.add("Listener2"));
        EventBus.getInstance().subscribe(EventType.ORDER_PLACED,
            e -> log.add("Listener3"));

        EventBus.getInstance().publish(new AppEvent(EventType.ORDER_PLACED, 100L));

        assertEquals(3, log.size(), "All 3 listeners must receive the event");
        assertTrue(log.contains("Listener1"));
        assertTrue(log.contains("Listener2"));
        assertTrue(log.contains("Listener3"));
    }

    @Test
    @DisplayName("publish() with no subscribers — no exception thrown")
    void testPublishWithNoSubscribers() {
        assertDoesNotThrow(() ->
            EventBus.getInstance().publish(
                new AppEvent(EventType.ORDER_CANCELLED, 99L)),
            "Publishing with no subscribers should not throw"
        );
    }

    @Test
    @DisplayName("AppEvent carries correct type and payload")
    void testAppEventPayload() {
        AppEvent event = new AppEvent(EventType.PAYMENT_DONE, 55L);
        assertEquals(EventType.PAYMENT_DONE, event.getType());
        assertEquals(55L, event.getPayload());
        assertNotNull(event.getOccurredAt());
    }
}
