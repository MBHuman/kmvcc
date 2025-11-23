package org.example.app

class Transaction(
    private val mvcc: MVCC,
    private val logicalClock: LogicalClock,
    private val ops: MutableList<Operation> = mutableListOf()
) {

    private var snapshotVersion: Long? = null
    private val localWrites = mutableMapOf<String, String>()

    fun begin() {
        snapshotVersion = logicalClock.getCurrent()
    }

    fun read(key: String): String? {
        if (key in localWrites) return localWrites[key]
        return mvcc.read(key, snapshotVersion!!)
    }

    fun write(key: String, value: String) {
        localWrites.put(key, value)
    }

    fun commit(): List<String?> {
        val snapshot = snapshotVersion!!
        val results = mutableListOf<String?>()

        for ((key, value) in localWrites) {
            val newVersion = logicalClock.sendOrLocal()
            mvcc.write(key, value, newVersion)
            results.add(value)
        }

        return results
    }
}
