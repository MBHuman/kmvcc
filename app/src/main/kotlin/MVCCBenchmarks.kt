package org.example.app

import org.openjdk.jmh.annotations.*
import java.util.concurrent.TimeUnit
import java.util.concurrent.Executors
import java.util.concurrent.Callable

@State(Scope.Benchmark)
@Fork(1)
@Warmup(iterations = 2)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
open class MVCCBenchmarks {

    private lateinit var storage: SimpleStorage

    @Setup(Level.Iteration)
    fun setup() {
        storage = SimpleStorage()
        // Запишем начальное значение для snapshot-бенчмарка
        runBlockingOrError {
            storage.runTransaction { tx ->
                tx.write("x", "INIT")
                listOf()
//                tx.addOperation(Operation.Write("x", "INIT"))
            }
        }
    }

    // ---------------------
    // 1. Single Write Bench
    // ---------------------

    @Benchmark
    fun writeBenchmark(): List<String?> = runBlockingOrError {
        storage.runTransaction { tx ->
            tx.write("x", "VAL")
            listOf()
        }
    }

    // --------------------
    // 2. Single Read Bench
    // --------------------

    @Benchmark
    fun readBenchmark(): List<String?> = runBlockingOrError {
        storage.runTransaction { tx ->
            tx.read("x")
            listOf()
        }
    }

    // ---------------------------------------------------
    // 3. Parallel Transactions Benchmark (Multi-threaded)
    // ---------------------------------------------------

    @Param("1", "2", "4", "8")
    private var threads: Int = 1

    @Benchmark
    fun parallelBenchmark() {
        val pool = Executors.newFixedThreadPool(threads)
        val tasks = (1..threads).map {
            Callable {
                runBlockingOrError {
                    storage.runTransaction { tx ->
                        tx.write("k$it", "V$it")
                        tx.read("k$it")
                        listOf()
                    }
                }
            }
        }
        pool.invokeAll(tasks)
        pool.shutdown()
    }
}

// Helper: синхронный вызов suspend-функции
fun <T> runBlockingOrError(block: suspend () -> T): T =
    kotlinx.coroutines.runBlocking { block() }
