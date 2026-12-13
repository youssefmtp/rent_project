package com.bfb.rental.interfaces.scheduler;

import com.bfb.rental.business.contrats.ContractsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class LateContractScheduler {
    private final ContractsService contracts;

    @Scheduled(cron = "0 5 0 * * *") // chaque jour à 00 h 05
    public void run() {
        contracts.processLateContracts();
    }
}
