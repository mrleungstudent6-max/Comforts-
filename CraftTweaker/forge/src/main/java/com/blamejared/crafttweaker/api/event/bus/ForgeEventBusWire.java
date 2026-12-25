package com.blamejared.crafttweaker.api.event.bus;

import com.blamejared.crafttweaker.api.event.ForgeEventCancellationCarrier;
import com.blamejared.crafttweaker.api.event.Phase;
import com.google.common.reflect.TypeToken;
import net.minecraftforge.eventbus.api.bus.CancellableEventBus;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.listener.Priority;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Wires the given {@link IEventBus} onto the {@link EventBus} of a Forge event, which is in the {@code BUS} field of its class. Some
 * Forge events are only the parent of the actual events: in that case the buses of the events that are nested in the class are used.
 *
 * <p>By default, all event {@link Phase}s are automatically wired according to the various {@link Priority} values provided by Forge.</p>
 *
 * @since 11.0.0
 */
public final class ForgeEventBusWire implements IEventBusWire {
    
    private static final IEventBusWire INSTANCE = new ForgeEventBusWire();
    
    private ForgeEventBusWire() {}
    
    /**
     * Obtains an instance of this class.
     *
     * @return An instance of this class.
     *
     * @since 11.0.0
     */
    public static IEventBusWire of() {
        
        return INSTANCE;
    }
    
    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public <T> void registerBusForDispatch(final TypeToken<T> eventType, final IEventBus<T> bus) {
        
        final List<EventBus<?>> forgeBuses = new ArrayList<>();
        this.discoverBuses(eventType.getRawType(), forgeBuses);
        if(forgeBuses.isEmpty()) {
            // Forge posts events without a bus, like CriticalHitEvent, on the bus of the event that they extend
            this.discoverParentBus(eventType.getRawType().getSuperclass(), forgeBuses);
        }
        if(forgeBuses.isEmpty()) {
            throw new IllegalArgumentException("Unable to wire EventBus to Forge bus for type " + eventType + ": it has no bus");
        }
        forgeBuses.forEach(forgeBus -> this.wire((EventBus) forgeBus, eventType.getRawType(), bus));
    }
    
    @SuppressWarnings({"rawtypes", "unchecked"})
    private <T> void wire(final EventBus forgeBus, final Class<? super T> eventType, final IEventBus<T> bus) {
        
        for(final Phase phase : Phase.values()) {
            final byte priority = switch(phase) {
                case EARLIEST -> Priority.HIGHEST;
                case NORMAL -> Priority.NORMAL;
                case LATEST -> Priority.LOWEST;
            };
            final Consumer<T> handler = event -> {
                if(eventType.isInstance(event)) {
                    bus.post(phase, event);
                }
            };
            if(forgeBus instanceof final CancellableEventBus cancellable) {
                final Predicate<T> listener = event -> ForgeEventCancellationCarrier.dispatch(event, handler);
                cancellable.addListener(priority, listener);
            } else {
                forgeBus.addListener(priority, handler);
            }
        }
    }
    
    private void discoverParentBus(final Class<?> eventType, final List<EventBus<?>> buses) {
        
        for(Class<?> type = eventType; type != null && buses.isEmpty(); type = type.getSuperclass()) {
            this.addOwnBus(type, buses);
        }
    }
    
    private void discoverBuses(final Class<?> eventType, final List<EventBus<?>> buses) {
        
        if(this.addOwnBus(eventType, buses)) {
            return;
        }
        for(final Class<?> child : eventType.getDeclaredClasses()) {
            if(eventType.isAssignableFrom(child)) {
                this.discoverBuses(child, buses);
            }
        }
    }
    
    private boolean addOwnBus(final Class<?> eventType, final List<EventBus<?>> buses) {
        
        try {
            final Field field = eventType.getDeclaredField("BUS");
            if(EventBus.class.isAssignableFrom(field.getType())) {
                buses.add((EventBus<?>) field.get(null));
                return true;
            }
        } catch(final NoSuchFieldException e) {
            // The events that are related to it may have a bus
        } catch(final IllegalAccessException e) {
            throw new IllegalArgumentException("Unable to wire EventBus to Forge bus for type " + eventType, e);
        }
        return false;
    }
    
}
