package com.danielfitoussi.swapcard.data.local

import android.database.SQLException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException

// The repositories promise IOException, which the screens show as a message. Room throws SQLException,
// for example when the phone's storage is full.
suspend fun savingToDatabase(save: suspend () -> Unit) {
    try {
        save()
    } catch (e: SQLException) {
        throw IOException(e)
    }
}

fun <T> Flow<T>.withDatabaseFailures(): Flow<T> = catch { cause ->
    throw if (cause is SQLException) IOException(cause) else cause
}
