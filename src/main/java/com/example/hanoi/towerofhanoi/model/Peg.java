package com.example.hanoi.towerofhanoi.model;

import java.util.ArrayDeque;
import java.util.Deque;

public class Peg {
    private String name;
    private Deque<Disk> stack = new ArrayDeque<>();

    public Peg(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Deque<Disk> getStack() {
        return stack;
    }

    public void push(Disk disk) {
        stack.push(disk);
    }

    public Disk pop() {
        return stack.pop();
    }

    public Disk peek() {
        return stack.peek();
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }

    public int size() {
        return stack.size();
    }

    @Override
    public String toString() {
        return name + stack.toString();
    }
}