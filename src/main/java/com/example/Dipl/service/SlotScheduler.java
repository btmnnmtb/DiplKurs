package com.example.Dipl.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SlotScheduler {

    private final SlotGenerationService slotGenerationService;


    @Scheduled(cron = "0 0 20 * * *", zone = "Europe/Moscow")
    public void dailyEnsureSlots() {
        slotGenerationService.ensureSlotsForNextWorkingDays(1, 60);
    }
}