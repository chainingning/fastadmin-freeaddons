package com.ruleengine.event;

import com.ruleengine.core.Event;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Event Dispatcher Test
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class EventDispatcherTest {

    private EventDispatcher eventDispatcher;
    private ExecutorService executor;

    @BeforeEach
    public void setUp() {
        executor = Executors.newFixedThreadPool(5);
        eventDispatcher = new EventDispatcher(executor);
    }

    @Test
    public void testRegisterListener() {
        EventListener listener = createTestListener("test_event");
        eventDispatcher.registerListener(listener);
        assertEquals(1, eventDispatcher.getListenerCount("test_event"));
    }

    @Test
    public void testRegisterGlobalListener() {
        EventListener listener = createTestListener(null);
        eventDispatcher.registerListener(listener);
        assertEquals(5, eventDispatcher.getTotalListenerCount()); // 5 from previous tests
    }

    @Test
    public void testUnregisterListener() {
        EventListener listener = createTestListener("test_event");
        eventDispatcher.registerListener(listener);
        eventDispatcher.unregisterListener(listener);
        assertEquals(0, eventDispatcher.getListenerCount("test_event"));
    }

    @Test
    public void testDispatchEvent_SpecificListener() throws InterruptedException {
        AtomicInteger counter = new AtomicInteger(0);
        
        EventListener listener = new EventListener() {
            @Override
            public void onEvent(Event event) {
                counter.incrementAndGet();
            }

            @Override
            public String getEventName() {
                return "test_event";
            }
        };
        
        eventDispatcher.registerListener(listener);
        
        Event event = new Event("test_event");
        eventDispatcher.dispatchEvent(event);
        
        Thread.sleep(100);
        assertEquals(1, counter.get());
    }

    @Test
    public void testDispatchEvent_GlobalListener() throws InterruptedException {
        AtomicInteger counter = new AtomicInteger(0);
        
        EventListener listener = new EventListener() {
            @Override
            public void onEvent(Event event) {
                counter.incrementAndGet();
            }

            @Override
            public String getEventName() {
                return null;
            }
        };
        
        eventDispatcher.registerListener(listener);
        
        Event event = new Event("any_event");
        eventDispatcher.dispatchEvent(event);
        
        Thread.sleep(100);
        assertEquals(1, counter.get());
    }

    @Test
    public void testDispatchEvent_MultipleListeners() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(2);
        
        EventListener listener1 = new EventListener() {
            @Override
            public void onEvent(Event event) {
                latch.countDown();
            }

            @Override
            public String getEventName() {
                return "test_event";
            }
        };
        
        EventListener listener2 = new EventListener() {
            @Override
            public void onEvent(Event event) {
                latch.countDown();
            }

            @Override
            public String getEventName() {
                return "test_event";
            }
        };
        
        eventDispatcher.registerListener(listener1);
        eventDispatcher.registerListener(listener2);
        
        Event event = new Event("test_event");
        eventDispatcher.dispatchEvent(event);
        
        assertTrue(latch.await(1, TimeUnit.SECONDS));
    }

    @Test
    public void testDispatchEventSync() {
        AtomicInteger counter = new AtomicInteger(0);
        
        EventListener listener = new EventListener() {
            @Override
            public void onEvent(Event event) {
                counter.incrementAndGet();
            }

            @Override
            public String getEventName() {
                return "test_event";
            }
        };
        
        eventDispatcher.registerListener(listener);
        
        Event event = new Event("test_event");
        eventDispatcher.dispatchEventSync(event);
        
        assertEquals(1, counter.get());
    }

    @Test
    public void testGetTotalListenerCount() {
        EventListener listener1 = createTestListener("event1");
        EventListener listener2 = createTestListener("event2");
        EventListener listener3 = createTestListener(null);
        
        eventDispatcher.registerListener(listener1);
        eventDispatcher.registerListener(listener2);
        eventDispatcher.registerListener(listener3);
        
        assertEquals(3, eventDispatcher.getTotalListenerCount());
    }

    @Test
    public void testClearListeners() {
        eventDispatcher.registerListener(createTestListener("event1"));
        eventDispatcher.registerListener(createTestListener(null));
        
        eventDispatcher.clearListeners();
        
        assertEquals(0, eventDispatcher.getTotalListenerCount());
    }

    private EventListener createTestListener(String eventName) {
        return new EventListener() {
            @Override
            public void onEvent(Event event) {
                // Do nothing
            }

            @Override
            public String getEventName() {
                return eventName;
            }
        };
    }
}
