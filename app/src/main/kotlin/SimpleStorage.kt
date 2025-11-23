package org.example.app

class SimpleStorage(
    val logicalClock: LogicalClock = LogicalClock(),
    val mvcc: MVCC = MVCC()
) {

    suspend fun runTransaction(block: suspend (Transaction) -> List<String?>): List<String?> {
        val tx = Transaction(mvcc, logicalClock)
        tx.begin()
        val res = block(tx)
        tx.commit()
        return res
    }
}