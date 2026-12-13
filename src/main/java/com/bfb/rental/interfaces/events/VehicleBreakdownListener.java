package com.bfb.rental.interfaces.events;

import com.bfb.rental.business.contrats.ContractsService;
import com.bfb.rental.business.vehicules.model.VehicleBrokenDown;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VehicleBreakdownListener {
    private final ContractsService contracts;

    @EventListener
    public void onBreakdown(VehicleBrokenDown event) {
        contracts.handleBreakdown(event.vehicleId());
    }
}
