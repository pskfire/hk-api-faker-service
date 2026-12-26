package com.manulife.hk.leetcode;



import java.util.HashMap;
import java.util.Map;

class LFUCache {

    private static class Node {
        int key, value, freq;
        Node prev, next;
        Node(int k, int v, int f) { key = k; value = v; freq = f; }
    }

    /** 双向链表：head 侧最新，tail 侧最旧 */
    private static class Bucket {
        final Node head = new Node(0, 0, 0);
        final Node tail = new Node(0, 0, 0);
        int size = 0;

        Bucket() { head.next = tail; tail.prev = head; }

        void addFirst(Node node) {
            node.prev = head;
            node.next = head.next;
            head.next.prev = node;
            head.next = node;
            size++;
        }

        void unlink(Node node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
            size--;
        }

        Node removeLast() {
            Node node = tail.prev;
            unlink(node);
            return node;
        }

        boolean isEmpty() { return size == 0; }
    }

    private final int capacity;
    private final Map<Integer, Node> nodes = new HashMap<>();
    private final Map<Integer, Bucket> buckets = new HashMap<>();
    private int minFreq = 0;

    public LFUCache(int capacity) {
        this.capacity = capacity;
    }

    public int get(int key) {
        Node node = nodes.get(key);
        if (node == null) return -1;
        touch(node);
        return node.value;
    }

    public void put(int key, int value) {
        if (capacity <= 0) return;   // 容量为 0 时任何 put 都直接丢弃

        Node node = nodes.get(key);
        if (node != null) {          // 已存在：改值 + 计数递增
            node.value = value;
            touch(node);
            return;
        }

        if (nodes.size() == capacity) {
            Bucket bucket = buckets.get(minFreq);  // minFreq 桶的尾部即淘汰目标
            Node victim = bucket.removeLast();
            nodes.remove(victim.key);
        }

        Node created = new Node(key, value, 1);    // 新键计数初始为 1
        nodes.put(key, created);
        buckets.computeIfAbsent(1, k -> new Bucket()).addFirst(created);
        minFreq = 1;                                // 新插入的键频率最低
    }

    /** 频率 +1，并从旧桶移到新桶头部 */
    private void touch(Node node) {
        int oldFreq = node.freq;
        Bucket oldBucket = buckets.get(oldFreq);
        oldBucket.unlink(node);

        if (oldBucket.isEmpty()) {
            buckets.remove(oldFreq);
            if (minFreq == oldFreq) minFreq++;      // 最小桶空了才上移
        }

        node.freq = oldFreq + 1;
        buckets.computeIfAbsent(node.freq, k -> new Bucket()).addFirst(node);
    }
}





