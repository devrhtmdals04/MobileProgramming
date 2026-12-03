package com.mope.app.ui

import com.mope.app.data.mock.MockData
import com.mope.app.data.model.Club
import com.mope.app.ui.components.LoadState
import com.mope.app.ui.screens.home.savedDirectoryState
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class SavedDirectoryStateTest {
    @Test fun failureIsDistinctFromEmptyAndRetryRestoresDirectory() = runTest {
        var online = false
        val directory = flow<List<Club>> {
            if (!online) throw java.io.IOException()
            emit(MockData.clubs)
        }
        val failed = savedDirectoryState(directory).toList()
        assertEquals(LoadState.Loading, failed.first())
        assertTrue(failed.last() is LoadState.Error)
        online = true
        assertEquals(LoadState.Content(MockData.clubs), savedDirectoryState(directory).toList().last())
    }
}
