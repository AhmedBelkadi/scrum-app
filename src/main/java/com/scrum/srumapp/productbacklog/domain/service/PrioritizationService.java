package com.scrum.srumapp.productbacklog.domain.service;

import com.scrum.srumapp.userstory.domain.model.UserStory;

public class PrioritizationService {

    public enum MoSCoW {
        MUST_HAVE(4),
        SHOULD_HAVE(3),
        COULD_HAVE(2),
        WONT_HAVE(1);

        private final int priorityWeight;

        MoSCoW(int priorityWeight) {
            this.priorityWeight = priorityWeight;
        }

        public int getPriorityWeight() {
            return priorityWeight;
        }
    }

    public static class PrioritizationCriteria {
        private final int businessValue; // 1-10
        private final int effort; // 1-10 (1 = low effort, 10 = high effort)
        private final int urgency; // 1-10
        private final int risk; // 1-10 (1 = low risk, 10 = high risk)
        private final boolean hasDependencies;
        private final MoSCoW moSCoW;

        public PrioritizationCriteria(int businessValue, int effort, int urgency, int risk, boolean hasDependencies, MoSCoW moSCoW) {
            if (businessValue < 1 || businessValue > 10) {
                throw new IllegalArgumentException("Business value must be between 1 and 10");
            }
            if (effort < 1 || effort > 10) {
                throw new IllegalArgumentException("Effort must be between 1 and 10");
            }
            if (urgency < 1 || urgency > 10) {
                throw new IllegalArgumentException("Urgency must be between 1 and 10");
            }
            if (risk < 1 || risk > 10) {
                throw new IllegalArgumentException("Risk must be between 1 and 10");
            }
            this.businessValue = businessValue;
            this.effort = effort;
            this.urgency = urgency;
            this.risk = risk;
            this.hasDependencies = hasDependencies;
            this.moSCoW = moSCoW;
        }

        public int getBusinessValue() {
            return businessValue;
        }

        public int getEffort() {
            return effort;
        }

        public int getUrgency() {
            return urgency;
        }

        public int getRisk() {
            return risk;
        }

        public boolean hasDependencies() {
            return hasDependencies;
        }

        public MoSCoW getMoSCoW() {
            return moSCoW;
        }
    }

    /**
     * Calculate priority using Value vs Effort method
     * Higher value/effort ratio = higher priority
     */
    public int calculateValueVsEffortPriority(PrioritizationCriteria criteria) {
        if (criteria.getEffort() == 0) {
            return 0;
        }
        // Value / Effort ratio, scaled to 1-100
        double ratio = (double) criteria.getBusinessValue() / criteria.getEffort();
        return (int) (ratio * 10);
    }

    /**
     * Calculate priority using WSJF (Weighted Shortest Job First)
     * WSJF = (Business Value + Urgency + Risk Reduction) / Effort
     */
    public double calculateWSJF(PrioritizationCriteria criteria) {
        if (criteria.getEffort() == 0) {
            return 0;
        }
        double numerator = criteria.getBusinessValue() + criteria.getUrgency() + (11 - criteria.getRisk());
        if (criteria.hasDependencies()) {
            numerator += 5; // Bonus for dependencies
        }
        return numerator / criteria.getEffort();
    }

    /**
     * Calculate final priority score combining all methods
     */
    public int calculateFinalPriority(PrioritizationCriteria criteria) {
        // MoSCoW weight
        int moSCoWWeight = criteria.getMoSCoW().getPriorityWeight() * 10;
        
        // Value vs Effort (0-100)
        int valueVsEffort = calculateValueVsEffortPriority(criteria);
        
        // WSJF normalized to 0-100
        double wsjf = calculateWSJF(criteria);
        int wsjfNormalized = (int) (wsjf * 5);
        
        // Final score: weighted combination
        int finalScore = moSCoWWeight + valueVsEffort + wsjfNormalized;
        
        return Math.max(1, Math.min(1000, finalScore)); // Clamp between 1 and 1000
    }

    /**
     * Apply priority to a UserStory based on criteria
     */
    public void prioritizeUserStory(UserStory userStory, PrioritizationCriteria criteria) {
        int priority = calculateFinalPriority(criteria);
        userStory.setPriority(priority);
    }
}
