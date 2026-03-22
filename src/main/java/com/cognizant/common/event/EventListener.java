package com.cognizant.common.event;

/**
 * EventListener — Observer Pattern Interface
 *
 * WHY THIS EXISTS:
 *   This is the Observer contract. Any class that wants to
 *   react to an application event must implement this interface.
 *
 * WHO IMPLEMENTS THIS:
 *   - ShippingServiceImpl  → listens for ORDER_PLACED
 *   - OrderServiceImpl     → listens for PAYMENT_DONE
 *
 * HOW IT WORKS:
 *   1. Subscriber implements EventListener
 *   2. Subscriber registers with EventBus:
 *        EventBus.getInstance().subscribe(EventType.ORDER_PLACED, this);
 *   3. When a publisher fires the event:
 *        EventBus.getInstance().publish(new AppEvent(ORDER_PLACED, orderId));
 *   4. EventBus calls onEvent() on every registered subscriber
 *
 * V2 MIGRATION NOTE:
 *   In V2 (Spring Boot), this interface is replaced by
 *   @EventListener annotation on methods in Service classes.
 *   The logic inside onEvent() moves into that annotated method.
 *
 * V3 MIGRATION NOTE:
 *   In V3, this becomes a Kafka @KafkaListener method.
 *   The logic inside onEvent() is identical — only the trigger changes.
 */
public interface EventListener {

    /**
     * Called by EventBus when an event this listener is subscribed to occurs.
     *
     * @param event the event that was fired, carrying type and payload
     */
    void onEvent(AppEvent event);
}
