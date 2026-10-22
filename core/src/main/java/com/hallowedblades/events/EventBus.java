package com.hallowedblades.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Publish / subscribe channel between the parts of the game.
 *
 * <p>The code that publishes an event does not know who listens to it. For example the camp
 * publishes {@link CampClearedEvent} and the bonus screen opens, without either class knowing
 * the other.</p>
 *
 * <pre>{@code
 * EventListener<BossKilledEvent> listener = event -> nextStage();
 * bus.subscribe(BossKilledEvent.class, listener);
 * bus.publish(new BossKilledEvent(1, false));
 * bus.unsubscribe(BossKilledEvent.class, listener); // in dispose()
 * }</pre>
 *
 * <p>Listeners are matched on the exact class of the event. A class that subscribes must
 * unsubscribe when it is disposed.</p>
 */
public class EventBus {

    private final Map<Class<? extends GameEvent>, List<EventListener<? extends GameEvent>>> listeners =
        new HashMap<>();

    /** Creates an event bus with no listener. */
    public EventBus() {
    }

    /**
     * Registers a listener for one type of event.
     *
     * @param type     class of the event
     * @param listener listener to call
     * @param <T>      type of event
     */
    public <T extends GameEvent> void subscribe(Class<T> type, EventListener<T> listener) {
        listeners.computeIfAbsent(type, key -> new ArrayList<>()).add(listener);
    }

    /**
     * Removes a listener.
     *
     * @param type     class of the event
     * @param listener listener given to {@link #subscribe(Class, EventListener)}
     * @param <T>      type of event
     */
    public <T extends GameEvent> void unsubscribe(Class<T> type, EventListener<T> listener) {
        List<EventListener<? extends GameEvent>> list = listeners.get(type);
        if (list != null) {
            list.remove(listener);
        }
    }

    /**
     * Sends an event to every listener of its class. Listeners may subscribe or unsubscribe
     * while the event is being sent.
     *
     * @param event event to send
     * @param <T>   type of event
     */
    @SuppressWarnings("unchecked")
    public <T extends GameEvent> void publish(T event) {
        List<EventListener<? extends GameEvent>> list = listeners.get(event.getClass());
        if (list == null) {
            return;
        }
        for (EventListener<? extends GameEvent> listener : new ArrayList<>(list)) {
            ((EventListener<T>) listener).onEvent(event);
        }
    }

    /** Removes every listener, for example when a run ends. */
    public void clear() {
        listeners.clear();
    }
}
