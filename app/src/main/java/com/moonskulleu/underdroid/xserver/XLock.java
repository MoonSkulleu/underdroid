package com.moonskulleu.underdroid.xserver;

public interface XLock extends AutoCloseable {
    @Override
    void close();
}
