package com.manulife.hk.leetcode;

import java.util.HashMap;
import java.util.Map;

class LRUCache {

    private static class Node {
        int key, value;
        Node prev, next;
        Node(int k, int v) { key = k; value = v; }
    }

    private final int capacity;
    private final Map<Integer, Node> cache = new HashMap<>();
    private final Node head = new Node(0, 0); // 哨兵：head.next 为最近使用
    private final Node tail = new Node(0, 0); // 哨兵：tail.prev 为最久未使用

    public LRUCache(int capacity) {
        this.capacity = capacity;
        head.next = tail;
        tail.prev = head;
    }

    public int get(int key) {
        Node node = cache.get(key);
        if (node == null) return -1;
        moveToFront(node);
        return node.value;
    }

    public void put(int key, int value) {
        Node node = cache.get(key);
        if (node != null) {              // 已存在：更新值并刷新为最近使用
            node.value = value;
            moveToFront(node);
            return;
        }
        if (cache.size() == capacity) {  // 容量满：逐出最久未使用
            Node lru = tail.prev;
            unlink(lru);
            cache.remove(lru.key);
        }
        Node created = new Node(key, value);
        cache.put(key, created);
        addToFront(created);
    }

    private void unlink(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void addToFront(Node node) {
        node.prev = head;
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
    }

    private void moveToFront(Node node) {
        unlink(node);
        addToFront(node);
    }
}