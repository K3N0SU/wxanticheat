package io.github.k3n0su.wxanticheat.util;

public final class DoubleRing {

    private final double[] data;
    private final int capacity;
    private int head;
    private int size;

    public DoubleRing(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        this.capacity = capacity;
        this.data = new double[capacity];
    }

    public void add(double value) {
        data[head] = value;
        head = (head + 1) % capacity;
        if (size < capacity) size++;
    }

    public int size() {
        return size;
    }

    public boolean isFull() {
        return size == capacity;
    }

    public double recent(int i) {
        return data[(head - 1 - i + capacity) % capacity];
    }

    public double[] toArrayOldestFirst() {
        double[] out = new double[size];
        for (int i = 0; i < size; i++) {
            out[i] = data[(head - size + i + capacity) % capacity];
        }
        return out;
    }

    public void clear() {
        head = 0;
        size = 0;
    }
}
