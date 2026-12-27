package com.aquila.hnpulse.dsa

/** O(1) get/put LRU cache: HashMap + hand-rolled doubly linked list. Head = most recent. */
class LruCache<K : Any, V : Any>(private val capacity: Int) {
    init { require(capacity > 0) { "capacity must be > 0" } }

    private class Node<K, V>(val key: K, var value: V) {
        var prev: Node<K, V>? = null
        var next: Node<K, V>? = null
    }

    private val map = HashMap<K, Node<K, V>>()
    private var head: Node<K, V>? = null
    private var tail: Node<K, V>? = null

    val size: Int @Synchronized get() = map.size

    @Synchronized
    fun get(key: K): V? {
        val node = map[key] ?: return null
        moveToFront(node)
        return node.value
    }

    @Synchronized
    fun put(key: K, value: V) {
        val existing = map[key]
        if (existing != null) {
            existing.value = value
            moveToFront(existing)
            return
        }
        val node = Node(key, value)
        map[key] = node
        addFront(node)
        if (map.size > capacity) {
            val lru = tail!!
            unlink(lru)
            map.remove(lru.key)
        }
    }

    private fun unlink(n: Node<K, V>) {
        val p = n.prev
        val x = n.next
        if (p != null) p.next = x else head = x
        if (x != null) x.prev = p else tail = p
        n.prev = null
        n.next = null
    }

    private fun addFront(n: Node<K, V>) {
        n.next = head
        head?.prev = n
        head = n
        if (tail == null) tail = n
    }

    private fun moveToFront(n: Node<K, V>) {
        if (head === n) return
        unlink(n)
        addFront(n)
    }
}
