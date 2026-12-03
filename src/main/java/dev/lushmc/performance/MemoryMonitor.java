
package dev.lushmc.performance;

public class MemoryMonitor {

    public static long getUsedMemory() {
        Runtime runtime = Runtime.getRuntime();

        return (runtime.totalMemory() - runtime.freeMemory())
                / 1024 / 1024;
    }

    public static long getAllocatedMemory() {
        Runtime runtime = Runtime.getRuntime();

        return runtime.totalMemory() / 1024 / 1024;
    }

    public static long getMaximumMemory() {
        Runtime runtime = Runtime.getRuntime();

        return runtime.maxMemory() / 1024 / 1024;
    }

    public static long getAvailableMemory() {
        return getMaximumMemory() - getUsedMemory();
    }

    public static double getMemoryUsagePercentage() {
        long maximum = getMaximumMemory();

        if (maximum <= 0) {
            return 0;
        }

        return (getUsedMemory() * 100.0) / maximum;
    }
}
