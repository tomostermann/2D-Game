package com.hallowedblades.events;

/**
 * Receives the events of one type.
 *
 * @param <T> type of event listened to
 */
@FunctionalInterface
public interface EventListener<T extends GameEvent> {

    /**
     * Called when an event of the listened type is published.
     *
     * @param event the event
     */
    void onEvent(T event);
}
