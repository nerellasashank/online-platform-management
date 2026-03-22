package com.cognizant.common.event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * EventBus — Singleton + Observer Pattern
 *
 * WHY SINGLETON:
 *   There must be exactly one EventBus in the application.
 *   If OrderService publishes to one EventBus instance and
 *   ShippingService subscribes to a different instance,
 *   the event is never received. One bus, shared by all.
 *
 * WHY OBSERVER:
 *   OrderService must not know about ShippingService.
 *   ShippingService must not know about OrderService.
 *   Both know only about EventBus and EventType.
 *   This is loose coupling — the foundation for V3 microservices.
 *
 * HOW IT WORKS:
 *   - subscribers map: EventType → List of EventListeners
 *   - subscribe(): adds a listener to a specific event type
 *   - publish(): finds all listeners for that type and calls onEvent()
 *
 * USAGE:
 *   // In AppContext.java (wiring):
 *   EventBus.getInstance().subscribe(EventType.ORDER_PLACED, shippingServiceImpl);
 *   EventBus.getInstance().subscribe(EventType.PAYMENT_DONE, orderServiceImpl);
 *
 *   // In OrderServiceImpl.checkout():
 *   EventBus.getInstance().publish(new AppEvent(EventType.ORDER_PLACED, orderId));
 *
 * V2 MIGRATION NOTE:
 *   Replace EventBus with Spring's ApplicationEventPublisher.
 *   publisher.publishEvent(new AppEvent(...)) — identical call.
 *   @EventListener on ShippingServiceImpl.onEvent() — identical logic.
 *
 * V3 MIGRATION NOTE:
 *   Replace EventBus.publish() with KafkaTemplate.send("order-placed", payload).
 *   Replace EventBus.subscribe() with @KafkaListener on ShippingServiceImpl.
 *   The business logic inside onEvent() is completely unchanged.
 */
public class EventBus {

    // ── Singleton Instance ────────────────────────────────────────────
    private static volatile EventBus instance;

    // ── Subscriber Registry ───────────────────────────────────────────
    // Key: EventType | Value: list of all listeners for that type
    private final Map<EventType, List<EventListener>> subscribers;

    // ── Private Constructor ───────────────────────────────────────────
    private EventBus() {
        subscribers = new HashMap<>();
        // Pre-populate map with empty lists for each event type
        for (EventType type : EventType.values()) {
            subscribers.put(type, new ArrayList<>());
        }
    }

    // ── getInstance ───────────────────────────────────────────────────
    /**
     * Returns the one and only EventBus instance.
     * Thread-safe via double-checked locking.
     */
    public static EventBus getInstance() {
        if (instance == null) {
            synchronized (EventBus.class) {
                if (instance == null) {
                    instance = new EventBus();
                }
            }
        }
        return instance;
    }

    // ── subscribe ─────────────────────────────────────────────────────
    /**
     * Registers a listener to receive events of the given type.
     *
     * Called in AppContext.java during application wiring:
     *   EventBus.getInstance().subscribe(EventType.ORDER_PLACED, shippingServiceImpl);
     *
     * @param type     the event type to listen for
     * @param listener the listener to notify when that event fires
     */
    public void subscribe(EventType type, EventListener listener) {
        subscribers.get(type).add(listener);
        System.out.println("[EventBus] Subscribed: " +
            listener.getClass().getSimpleName() + " → " + type);
    }

    // ── unsubscribe ───────────────────────────────────────────────────
    /**
     * Removes a listener from a specific event type.
     * Useful in tests to reset state between test cases.
     */
    public void unsubscribe(EventType type, EventListener listener) {
        subscribers.get(type).remove(listener);
    }

    // ── publish ───────────────────────────────────────────────────────
    /**
     * Fires an event to all registered listeners for its type.
     *
     * Called by domain services after completing an operation:
     *   EventBus.getInstance().publish(new AppEvent(EventType.ORDER_PLACED, orderId));
     *
     * Delivery is synchronous — all listeners are called before
     * this method returns. This is fine for V1 (single-threaded CLI).
     * In V3, Kafka makes this asynchronous automatically.
     *
     * @param event the event to broadcast
     */
    public void publish(AppEvent event) {
        List<EventListener> eventListeners = subscribers.get(event.getType());
        if (eventListeners == null || eventListeners.isEmpty()) {
            System.out.println("[EventBus] No listeners for: " + event.getType());
            return;
        }
        System.out.println("[EventBus] Publishing: " + event.getType() +
            " to " + eventListeners.size() + " listener(s)");
        for (EventListener listener : eventListeners) {
            listener.onEvent(event);
        }
    }

    // ── clearAll ──────────────────────────────────────────────────────
    /**
     * Removes all subscriptions.
     * Used in unit tests to reset EventBus state between tests.
     */
    public void clearAll() {
        for (EventType type : EventType.values()) {
            subscribers.get(type).clear();
        }
    }
}
