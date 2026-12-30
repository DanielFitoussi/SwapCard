package com.danielfitoussi.swapcard.testing

import androidx.room3.executeSQL
import androidx.room3.useWriterConnection
import com.danielfitoussi.swapcard.data.local.SwapCardDatabase
import com.danielfitoussi.swapcard.data.local.swapCardDatabase
import org.robolectric.RuntimeEnvironment
import java.io.IOException

// The app's own database, on Robolectric's SQLite. It is a file, so a closed one can be opened again.
// Robolectric gives each test an empty app folder.
fun testDatabase(): SwapCardDatabase = swapCardDatabase(RuntimeEnvironment.getApplication())

// From now on SQLite refuses every change to the table.
suspend fun SwapCardDatabase.refuseChangesTo(table: String) = useWriterConnection { connection ->
    listOf("INSERT", "UPDATE", "DELETE").forEach { change ->
        connection.executeSQL(
            "CREATE TRIGGER refuse_$change BEFORE $change ON $table BEGIN SELECT RAISE(ABORT, 'refused'); END"
        )
    }
}

// Undoes refuseChangesTo.
suspend fun SwapCardDatabase.allowChanges() = useWriterConnection { connection ->
    listOf("INSERT", "UPDATE", "DELETE").forEach { connection.executeSQL("DROP TRIGGER refuse_$it") }
}

// From now on every read of the table fails.
suspend fun SwapCardDatabase.drop(table: String) = useWriterConnection { it.executeSQL("DROP TABLE $table") }

suspend fun failsWithIOException(block: suspend () -> Unit): Boolean = try {
    block()
    false
} catch (expected: IOException) {
    true
}
