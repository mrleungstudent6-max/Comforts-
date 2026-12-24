package com.blamejared.crafttweaker.api.event;

import net.minecraftforge.eventbus.api.event.characteristic.Cancellable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;

/**
 * Represents the cancellation carrier for all cancellable Forge events.
 *
 * <p>Forge events do not know if they are canceled, because a listener cancels an event by returning {@code true}. This carrier therefore
 * remembers it for the events that are currently being dispatched on a thread.</p>
 *
 * @param <T> The type of the event.
 *
 * @since 11.0.0
 */
public final class ForgeEventCancellationCarrier<T> implements IEventCancellationCarrier<T> {
    
    private static final class Dispatch {
        
        private final Object event;
        private boolean canceled;
        
        private Dispatch(final Object event) {
            
            this.event = event;
        }
        
    }
    
    private static final ThreadLocal<Deque<Dispatch>> DISPATCHES = ThreadLocal.withInitial(ArrayDeque::new);
    private static final ForgeEventCancellationCarrier<?> INSTANCE = new ForgeEventCancellationCarrier<>();
    
    private ForgeEventCancellationCarrier() {}
    
    @SuppressWarnings("unchecked")
    public static <T> IEventCancellationCarrier<T> of() {
        
        return (IEventCancellationCarrier<T>) INSTANCE;
    }
    
    /**
     * Hands an event to a handler.
     *
     * @return Whether the event was canceled by the handler.
     */
    public static <E> boolean dispatch(final E event, final Consumer<E> handler) {
        
        final Deque<Dispatch> dispatches = DISPATCHES.get();
        final Dispatch dispatch = new Dispatch(event);
        dispatches.push(dispatch);
        try {
            handler.accept(event);
        } finally {
            dispatches.pop();
        }
        return dispatch.canceled;
    }
    
    @Override
    public boolean isCanceled(final T event) {
        
        final Dispatch dispatch = find(event);
        return dispatch != null && dispatch.canceled;
    }
    
    @Override
    public void cancel(final T event) {
        
        final Dispatch dispatch = find(event);
        if(dispatch == null || !(event instanceof Cancellable)) {
            throw new IllegalStateException("Events can only be canceled while they are being handled: " + event);
        }
        dispatch.canceled = true;
    }
    
    private static Dispatch find(final Object event) {
        
        for(final Dispatch dispatch : DISPATCHES.get()) {
            if(dispatch.event == event) {
                return dispatch;
            }
        }
        return null;
    }
    
}
