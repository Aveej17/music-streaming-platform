package com.jeeva.musicstreaming.cache.lock;

public interface DistributedLockService {

    String tryLock(String key);

    void unlock(String key, String lockId);
}