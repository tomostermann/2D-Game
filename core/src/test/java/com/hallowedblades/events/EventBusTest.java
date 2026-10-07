package com.hallowedblades.events;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventBusTest {

    @Test
    void listenerReceivesPublishedEvent() {
        EventBus bus = new EventBus();
        List<BossKilledEvent> received = new ArrayList<>();
        bus.subscribe(BossKilledEvent.class, received::add);

        bus.publish(new BossKilledEvent(1, false));

        assertEquals(List.of(new BossKilledEvent(1, false)), received);
    }

    @Test
    void listenerOnlyReceivesItsType() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        bus.subscribe(BossKilledEvent.class, received::add);

        bus.publish(new CampClearedEvent(1, 3));

        assertTrue(received.isEmpty());
    }

    @Test
    void unsubscribedListenerReceivesNothing() {
        EventBus bus = new EventBus();
        List<BossKilledEvent> received = new ArrayList<>();
        EventListener<BossKilledEvent> listener = received::add;
        bus.subscribe(BossKilledEvent.class, listener);

        bus.unsubscribe(BossKilledEvent.class, listener);
        bus.publish(new BossKilledEvent(1, false));

        assertTrue(received.isEmpty());
    }

    @Test
    void listenerCanUnsubscribeWhileReceiving() {
        EventBus bus = new EventBus();
        List<String> calls = new ArrayList<>();
        EventListener<CampClearedEvent> first = new EventListener<>() {
            @Override
            public void onEvent(CampClearedEvent event) {
                calls.add("first");
                bus.unsubscribe(CampClearedEvent.class, this);
            }
        };
        bus.subscribe(CampClearedEvent.class, first);
        bus.subscribe(CampClearedEvent.class, event -> calls.add("second"));

        bus.publish(new CampClearedEvent(1, 3));
        bus.publish(new CampClearedEvent(2, 3));

        assertEquals(List.of("first", "second", "second"), calls);
    }

    @Test
    void campClearedKnowsWhenAllCampsAreDone() {
        assertTrue(new CampClearedEvent(3, 3).allCampsCleared());
        assertEquals(false, new CampClearedEvent(2, 3).allCampsCleared());
    }
}
