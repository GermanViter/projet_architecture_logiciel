package com.rpg.domain.item;
import com.rpg.domain.item.exceptions.*;
import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Inventory {

    public static final int DEFAULT_CAPACITY = 10;

    private final int capacity;
    private final List<Item> items;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public Inventory() {
        this(DEFAULT_CAPACITY);
    }

    public Inventory(int capacity) {
        this.capacity = capacity;
        this.items = new ArrayList<>();
    }

    public void addItem(Item item) {
        lock.writeLock().lock();
        try {
            if (items.size() >= capacity) {
                throw new InventoryFullException();
            }
            items.add(item);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void removeItem(Item item) {
        lock.writeLock().lock();
        try {
            if (!items.contains(item)) {
                throw new ItemNotOwnedException(item);
            }
            items.remove(item);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean contains(Item item) {
        lock.readLock().lock();
        try {
            return items.contains(item);
        } finally {
            lock.readLock().unlock();
        }
    }

    public boolean isFull() {
        lock.readLock().lock();
        try {
            return items.size() >= capacity;
        } finally {
            lock.readLock().unlock();
        }
    }

    public int size() {
        lock.readLock().lock();
        try {
            return items.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<Item> items() {
        lock.readLock().lock();
        try {
            return List.copyOf(items);
        } finally {
            lock.readLock().unlock();
        }
    }
}