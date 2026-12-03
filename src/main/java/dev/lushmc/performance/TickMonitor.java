
package dev.lushmc.performance;

import org.bukkit.scheduler.BukkitRunnable;

public class TickMonitor extends BukkitRunnable {

    private static final int SAMPLE_COUNT = 5;
    private static final long SAMPLE_INTERVAL = 1000L;

    private final double[] tpsSamples = new double[SAMPLE_COUNT];

    private long lastTickTime;
    private long lastSampleTime;
    private long tickCount;

    private int sampleIndex;
    private int samplesTaken;

    private double averageTickTime;
    private double currentTPS;

    private double highestTPS;
    private double lowestTPS = Double.MAX_VALUE;

    public TickMonitor() {
        long now = System.nanoTime();

        lastTickTime = now;
        lastSampleTime = now;
    }

    @Override
    public void run() {
        long currentTime = System.nanoTime();

        double tickInterval =
                (currentTime - lastTickTime) / 1_000_000.0;

        lastTickTime = currentTime;

        if (averageTickTime == 0) {
            averageTickTime = tickInterval;
        } else {
            averageTickTime = (averageTickTime * 0.8)
                    + (tickInterval * 0.2);
        }

        tickCount++;

        long elapsedTime = currentTime - lastSampleTime;

        if (elapsedTime >= SAMPLE_INTERVAL * 1_000_000L) {

            double elapsedSeconds =
                    elapsedTime / 1_000_000_000.0;

            double measuredTPS = tickCount / elapsedSeconds;

            tpsSamples[sampleIndex] = measuredTPS;

            sampleIndex = (sampleIndex + 1) % SAMPLE_COUNT;

            if (samplesTaken < SAMPLE_COUNT) {
                samplesTaken++;
            }

            double totalTPS = 0;

            for (int i = 0; i < samplesTaken; i++) {
                totalTPS += tpsSamples[i];
            }

            currentTPS = totalTPS / samplesTaken;

            if (currentTPS > highestTPS) {
                highestTPS = currentTPS;
            }

            if (currentTPS < lowestTPS) {
                lowestTPS = currentTPS;
            }

            tickCount = 0;
            lastSampleTime = currentTime;
        }
    }

    public double getTPS() {
        return currentTPS;
    }

    public double getHighestTPS() {
        return highestTPS;
    }

    public double getLowestTPS() {
        return lowestTPS == Double.MAX_VALUE ? 0 : lowestTPS;
    }

    public double getAverageTickTime() {
        return averageTickTime;
    }
}
