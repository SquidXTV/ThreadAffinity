package me.squidxtv.affinity.provider;

import me.squidxtv.affinity.util.FFM;
import me.squidxtv.affinity.ThreadAffinity;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.util.BitSet;
import java.util.OptionalInt;

import static java.lang.foreign.ValueLayout.*;

public class WindowsThreadAffinityProvider implements ThreadAffinityProvider {

    private static final SymbolLookup KERNEL32 = FFM.lookup("kernel32").orElseThrow();

    private static final MethodHandle GET_CURRENT_THREAD = FFM.method(KERNEL32,
            "GetCurrentThread",
            FunctionDescriptor.of(ADDRESS)
    ).orElseThrow();

    private static final MethodHandle SET_THREAD_AFFINITY = FFM.method(KERNEL32,
            "SetThreadAffinityMask",
            FunctionDescriptor.of(JAVA_LONG, ADDRESS, JAVA_LONG)
    ).orElseThrow();

    private static final MethodHandle SET_THREAD_IDEAL_PROC = FFM.method(KERNEL32,
            "SetThreadIdealProcessor",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT)
    ).orElseThrow();

    private static final MethodHandle GET_CURRENT_CORE = FFM.method(KERNEL32,
            "GetCurrentProcessorNumber",
            FunctionDescriptor.of(JAVA_INT)
    ).orElseThrow();

    @Override
    public boolean pin(int core, ThreadAffinity.Mode mode) {
        BitSet mask = new BitSet();
        mask.set(core);
        return pin(mask, mode);
    }

    @Override
    public boolean pin(BitSet mask, ThreadAffinity.Mode mode) {
        return switch (mode) {
            case SOFT -> setIdealProcessor(mask);
            case HARD -> setHardMask(mask);
            case NONE -> pin(ThreadAffinityProvider.allCores(), ThreadAffinity.Mode.HARD);
        };
    }

    @Override
    public OptionalInt getCurrentCore() {
        try {
            return OptionalInt.of((int) GET_CURRENT_CORE.invokeExact());
        } catch (Throwable _) {
            return OptionalInt.empty();
        }
    }

    private static boolean setIdealProcessor(BitSet mask) {
        if (mask.cardinality() != 1) {
            throw new IllegalArgumentException("You can only pin to exactly one ideal processor at a time.");
        }

        try {
            MemorySegment handle = (MemorySegment) GET_CURRENT_THREAD.invokeExact();
            int previous = (int) SET_THREAD_IDEAL_PROC.invokeExact(handle, mask.nextSetBit(0));
            return previous != -1;
        } catch (Throwable _) { return false; }
    }

    private static boolean setHardMask(BitSet mask) {
        try {
            MemorySegment handle = (MemorySegment) GET_CURRENT_THREAD.invokeExact();
            long previous = (long) SET_THREAD_AFFINITY.invokeExact(handle, mask.toLongArray()[0]);
            return previous != 0;
        } catch (Throwable _) { return false; }
    }

}
