import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.example.app.SimpleStorage
import kotlin.test.Test
import kotlin.test.assertEquals

class MVCCConcurrencyTest {

    @Test
    fun testConcurrentSnapshotAndWrites() = runBlocking {

        val storage = SimpleStorage()

        // 1. Изначально x = "OLD"
        storage.runTransaction { tx ->
            tx.write("x", "OLD")
            listOf()
        }

        // === Транзакция 1: читает и спит (чтобы застать старую версию) ===
        val job1 = async {
            storage.runTransaction { tx ->
                delay(30)
                val tx1data = tx.read("x")
                assertEquals(tx1data, "OLD")
                listOf(tx1data)
            }
        }

        // === Транзакция 2: пишет новую версию раньше T1.read ===
        val job2 = async {
            storage.runTransaction { tx ->
                tx.write("x", "NEW")
                val data = tx.read("x")
                assertEquals(data, "NEW")

                listOf(data)
            }
        }

        val r1 = job1.await()
        val r2 = job2.await()

        println("T1 = $r1")
        println("T2 = $r2")

        assertEquals("OLD", r1[0])
        assertEquals("NEW", r2[0])

        val latest = storage.logicalClock.getCurrent()
        assertEquals(2, latest)
    }


}