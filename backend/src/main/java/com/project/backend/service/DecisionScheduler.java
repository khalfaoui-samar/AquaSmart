package com.project.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DecisionScheduler {

    @Autowired
    private DecisionService decisionService;

    @Scheduled(cron = "0 0 * * * *")
    public void scheduledDecisionCheck() {
        System.out.println("[SCHEDULER] Verification automatique...");
        try {
            decisionService.verifierTousLesSystemes(null);
            System.out.println("[SCHEDULER] OK");
        } catch (Exception e) {
            System.err.println("[SCHEDULER] Erreur: " + e.getMessage());
        }
    }

    @Scheduled(cron = "0 */5 * * * *")
    public void frequentCheckForCriticalSystems() {
        // Verification frequente pour systemes en alerte
    }
}
