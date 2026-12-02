import java.util.*;

public class AgingManager {
    private static final int AGING_INTERVAL = 4;
    private static final int MIN_PRIORITY = 0;

    public int getTier2WaitTime(Process p, int currentTime) {
        if (p == null || p.tier2EnterTime < 0 || currentTime <= p.tier2EnterTime) {
            return 0;
        }
        return currentTime - p.tier2EnterTime;
    }

    public List<String> applyAging(ACSTier2 tier2, int currentTime) {
        List<String> logs = new ArrayList<>();
        if (tier2 == null) {
            return logs;
        }

        for (Process p : tier2.getQueue()) {
            int waitTime = getTier2WaitTime(p, currentTime);
            int boost = waitTime / AGING_INTERVAL;
            int updatedPriority = Math.max(MIN_PRIORITY, p.initialPriority - boost);
            p.effectivePriority = updatedPriority;

            if (boost > 0) {
                logs.add(String.format(
                    "%s: Waited from T=%d to T=%d (%d units). Aging: floor(%d/%d) = %d. Effective Priority = %d - %d = %d",
                    p.id, p.tier2EnterTime, currentTime, waitTime,
                    waitTime, AGING_INTERVAL, boost,
                    p.initialPriority, boost, updatedPriority
                ));
            } else {
                logs.add(String.format(
                    "%s: Waited from T=%d to T=%d (%d units). Effective Priority = %d",
                    p.id, p.tier2EnterTime, currentTime, waitTime, updatedPriority
                ));
            }
        }
        return logs;
    }
}