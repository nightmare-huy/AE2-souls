package dev.ae2souls.ae2;

import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;

public interface SoulTarget {
    int insert(int amount, ISoulHandler.Action action);

    int extract(int maxDrain, ISoulHandler.Action action);

    long getStoredSouls();

    boolean isExtractable();
}
