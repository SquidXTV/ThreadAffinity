package me.squidxtv.affinity.provider;

import me.squidxtv.affinity.ThreadAffinity;

import java.util.BitSet;
import java.util.OptionalInt;

public interface ThreadAffinityProvider {

    boolean pin(int core, ThreadAffinity.Mode mode);
    boolean pin(BitSet mask, ThreadAffinity.Mode mode);
    OptionalInt getCurrentCore();

    static BitSet allCores() {
        BitSet all = new BitSet();
        all.set(0, Runtime.getRuntime().availableProcessors());
        return all;
    }

}
