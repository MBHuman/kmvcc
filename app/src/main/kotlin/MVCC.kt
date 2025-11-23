package org.example.app

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentSkipListMap

class MVCC {

//    private val versions = mutableMapOf<String, MutableMap<Long, String>>()
    private val versions = ConcurrentHashMap<String, ConcurrentSkipListMap<Long, String>>()

    fun read(key: String, version: Long): String? {
        val kv = versions[key] ?: return null

        return kv.filterKeys { it <= version }
            .maxByOrNull { it.key }
            ?.value
    }

    fun write(key: String, value: String, version: Long) {
        val map = versions.computeIfAbsent(key) {
            ConcurrentSkipListMap()
        }

        map[version] = value
    }
}