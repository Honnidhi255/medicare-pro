package com.medicare.pro.scheduler;

import com.medicare.pro.service.DoseLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DoseLogScheduler {

    private static final Logger log = LoggerFactory.getLogger(DoseLogScheduler.class);

    private final DoseLogService doseLogService;

    public DoseLogScheduler(DoseLogService doseLogService) {
        this.doseLogService = doseLogService;
    }

    // run once when the app finishes starting up, so today's logs aren't empty
    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        int created = doseLogService.generateTodayDoseLogs();
        log.info("[scheduler] Generated {} dose log(s) for today (startup run)", created);
    }

    // then run every day at 00:05 - equivalent to node-cron's "5 0 * * *"
    @Scheduled(cron = "0 5 0 * * *")
    public void dailyRun() {
        int created = doseLogService.generateTodayDoseLogs();
        log.info("[scheduler] Generated {} dose log(s) for today (daily run)", created);
    }
}
