package com.aquila.hnpulse.dsa

/** Prefix tree mapping words to the ids of items containing them. */
class Trie {
    private class Node {
        val children = HashMap<Char, Node>()
        val ids = LinkedHashSet<Int>()
    }

    private val root = Node()

    fun insert(word: String, id: Int) {
        var cur = root
        for (c in word.lowercase()) {
            cur = cur.children.getOrPut(c) { Node() }
            cur.ids.add(id)
        }
    }

    /** Ids of every item with a word starting with [prefix]. O(len(prefix)). */
    fun searchPrefix(prefix: String): Set<Int> {
        var cur = root
        for (c in prefix.lowercase()) cur = cur.children[c] ?: return emptySet()
        return cur.ids
    }
}

/** Multi-word prefix search over titles: every query token must prefix-match some word. */
class TitleIndex {
    private val trie = Trie()
    private val token = Regex("[a-z0-9]+")

    private fun tokens(s: String) = token.findAll(s.lowercase()).map { it.value }.toList()

    fun add(id: Int, title: String) = tokens(title).forEach { trie.insert(it, id) }

    /** Returns null for a blank query (meaning "no filter"). */
    fun search(query: String): Set<Int>? {
        val qs = tokens(query)
        if (qs.isEmpty()) return null
        return qs.map { trie.searchPrefix(it) }.reduce { a, b -> a intersect b }
    }
}
