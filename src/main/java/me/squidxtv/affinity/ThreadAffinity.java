package me.squidxtv.affinity;

import me.squidxtv.affinity.provider.ThreadAffinityProvider;
import me.squidxtv.affinity.provider.WindowsThreadAffinityProvider;
import me.squidxtv.affinity.util.Platform;

import java.util.BitSet;
import java.util.OptionalInt;

public final class ThreadAffinity {

    public enum Mode {
        HARD,
        SOFT,
        NONE
    }

    private ThreadAffinity() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated.");
    }

    private static final ThreadAffinityProvider PROVIDER = switch (Platform.current()) {
        case WINDOWS -> new WindowsThreadAffinityProvider();
        case LINUX -> throw new UnsupportedOperationException("Not implemented yet.");
        case OTHER -> throw new UnsupportedOperationException("This is a utility class and cannot be instantiated.");
    };

    public static boolean pin(int core, Mode mode) {
        return PROVIDER.pin(core, mode);
    }

    public static boolean pin(BitSet mask, Mode mode) {
        return PROVIDER.pin(mask, mode);
    }

    public static OptionalInt getCurrentCore() {
        return PROVIDER.getCurrentCore();
    }

}
