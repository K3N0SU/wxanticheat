package io.github.k3n0su.wxanticheat.util;

import java.util.ArrayList;
import java.util.List;

public final class RingBuffer<T> {

    private final Object[] data;
    private final int capacity;
    private int head;
    private int size;

    public RingBuffer(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        this.capacity = capacity;
        this.data = new Object[capacity];
    }

    public void add(T value) {
        data[head] = value;
        head = (head + 1) % capacity;
        if (size < capacity) size++;
    }

    @SuppressWarnings("unchecked")
    public T recent(int i) {
        if (i < 0 || i >= size) return null;
        int idx = (head - 1 - i + capacity) % capacity;
        return (T) data[idx];
    }

    @SuppressWarnings("unchecked")
    public T newest() {
        return size == 0 ? null : (T) recent(0);
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return capacity;
    }

    public boolean isFull() {
        return size == capacity;
    }

    @SuppressWarnings("unchecked")
    public List<T> toListOldestFirst() {
        List<T> out = new ArrayList<>(size);
        for (int i = size - 1; i >= 0; i--) {
            out.add((T) recent(i));
        }
        return out;
    }

    public void clear() {
        for (int i = 0; i < capacity; i++) data[i] = null;
        head = 0;
        size = 0;
    }
}
