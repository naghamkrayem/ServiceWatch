package com.example.service_watchproject.protocol.sdk;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class BoundedLogQueue {
    private final int capacity;
    private final ArrayBlockingQueue<String> queue;
    private final AtomicLong droppedCount = new AtomicLong(0);

    public BoundedLogQueue(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
        }
        this.capacity = capacity;
        this.queue = new ArrayBlockingQueue<>(capacity);
    }

    /**
     * Non-blocking enqueue. Returns true if queued, or false if full (increments dropped counter).
     */
    public boolean offer(String jsonLogLine) {
        if (jsonLogLine == null) {
            return false;
        }
        boolean accepted = queue.offer(jsonLogLine);
        if (!accepted) {
            droppedCount.incrementAndGet();
        }
        return accepted;
    }

    public String poll(long timeout, TimeUnit unit) throws InterruptedException {
        return queue.poll(timeout, unit);
    }

    public int drainTo(List<String> target, int maxElements) {
        return queue.drainTo(target, maxElements);
    }

    public List<String> drainAll() {
        List<String> drained = new ArrayList<>();
        queue.drainTo(drained);
        return drained;
    }

    public int size() {
        return queue.size();
    }

    public int remainingCapacity() {
        return queue.remainingCapacity();
    }

    public int getCapacity() {
        return capacity;
    }

    public long getDroppedCount() {
        return droppedCount.get();
    }
}
