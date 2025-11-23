package org.example.app

// Lamport Clock
class LogicalClock {
    private var counter: Long = 0

    @Synchronized
    fun getCurrent(): Long {
        return counter
    }

    @Synchronized
    fun sendOrLocal(): Long {
        counter++
        return counter
    }

    @Synchronized
    fun receive(messageCounter: Long): Long {
        counter = maxOf(counter, messageCounter) + 1
        return counter
    }
}