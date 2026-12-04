package com.mope.app.data

import com.mope.app.data.model.Promotion
import com.mope.app.data.remote.club.combinePromotions
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class PromotionFeedTest {
    private val posts = listOf(Promotion("p", "club", "title", "body"))
    private val offline = flow<List<Promotion>> { throw IOException("offline") }

    @Test fun healthySourceSurvivesEitherFailure() = runTest {
        assertEquals(posts, combinePromotions(flowOf(posts), offline).last())
        assertEquals(posts, combinePromotions(offline, flowOf(posts)).last())
    }

    @Test fun slowDirectoryDoesNotDelayPosts() = runTest {
        assertEquals(posts, combinePromotions(flowOf(posts), flow { awaitCancellation() }).first())
    }

    @Test fun emptySourceCannotHideFailureOfOtherSource() = runTest {
        val empty = flowOf(emptyList<Promotion>())
        for (results in listOf(combinePromotions(empty, offline), combinePromotions(offline, empty))) {
            assertTrue(runCatching { results.last() }.exceptionOrNull() is IOException)
        }
        assertEquals(emptyList<Promotion>(), combinePromotions(empty, empty).last())
    }

    @Test fun bothFailuresReachTheErrorScreen() = runTest {
        val result = runCatching { combinePromotions(offline, offline).toList() }
        assertTrue(result.exceptionOrNull() is IOException)
    }
}
