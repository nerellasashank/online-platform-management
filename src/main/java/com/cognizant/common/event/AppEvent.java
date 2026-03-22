package com.cognizant.common.event;

import java.time.LocalDateTime;

/**
 * AppEvent — the message passed between domains via EventBus
 *
 * WHY THIS EXISTS:
 *   When OrderService fires ORDER_PLACED, it needs to tell
 *   ShippingService which order was placed, who the user is,
 *   and what the shipping address is — without ShippingService
 *   importing anything from the order package.
 *
 *   AppEvent carries this data as a generic payload (Object).
 *   The subscriber casts it to the expected type (e.g. Long orderId).
 *
 * EXAMPLE:
 *   // Publisher (OrderServiceImpl):
 *   AppEvent event = new AppEvent(EventType.ORDER_PLACED, orderId);
 *   EventBus.getInstance().publish(event);
 *
 *   // Subscriber (ShippingServiceImpl):
 *   public void onEvent(AppEvent event) {
 *       if (event.getType() == EventType.ORDER_PLACED) {
 *           Long orderId = (Long) event.getPayload();
 *           shippingService.createShipment(orderId);
 *       }
 *   }
 *
 * V3 MIGRATION NOTE:
 *   AppEvent becomes a JSON message body on a Kafka topic.
 *   payload is serialized to JSON by Jackson.
 */
public class AppEvent {

    private final EventType    type;       // what happened
    private final Object       payload;    // the data (orderId, paymentId, etc.)
    private final LocalDateTime occurredAt; // when it happened

    /**
     * @param type    the event type (ORDER_PLACED, PAYMENT_DONE, etc.)
     * @param payload the data relevant to this event (cast by subscriber)
     */
    public AppEvent(EventType type, Object payload) {
        this.type       = type;
        this.payload    = payload;
        this.occurredAt = LocalDateTime.now();
    }

    public EventType getType() {
        return type;
    }

    public Object getPayload() {
        return payload;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    @Override
    public String toString() {
        return "AppEvent{type=" + type +
               ", payload=" + payload +
               ", at=" + occurredAt + "}";
    }
}
