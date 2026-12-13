package com.bfb.rental.infrastructures.events.vehicules;

import com.bfb.rental.business.vehicules.model.VehicleBrokenDown;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VehicleEventPublisher {
    private final ApplicationEventPublisher publisher;

    public void publishBreakdown(UUID vehicleId) {
        publisher.publishEvent(new VehicleBrokenDown(vehicleId));
    }
}
