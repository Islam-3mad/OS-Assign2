public class AgingManager {
    private static final int AGING_INTERVAL = 4;
    private static final int MIN_PRIORITY = 0;

    public int getTier2WaitTime(Process p, int currentTime) {
        if (p == null || p.tier2EnterTime < 0 || currentTime <= p.tier2EnterTime) {
            return 0;
        }
        return currentTime - p.tier2EnterTime;
    }

    public void applyAging(ACSTier2 tier2, int currentTime) {
        if (tier2 == null) {
            return;
        }

        for (Process p : tier2.getQueue()) {
            int waitTime = getTier2WaitTime(p, currentTime);
            int boost = waitTime / AGING_INTERVAL;
            p.effectivePriority = Math.max(MIN_PRIORITY, p.initialPriority - boost);
        }
    }
}