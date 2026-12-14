package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.RefreshState
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.models.SortOrder
import com.sauerwein.booktracker.data.ApplicationScope
import com.sauerwein.booktracker.data.auth.respondJson
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class RoomBookRepositoryTest {
    private val dao = FakeBookDao()
    private val daos = FakeBookDaoProvider(dao)
    private val local = BookLocalDataSource(daos)

    /** Null answers with a server error. */
    private var listAnswer: String? = "[]"
    private var bookAnswer: String? = null
    private var listRequests = 0

    /** While set, requests wait until the test completes it. */
    private var gate: CompletableDeferred<Unit>? = null

    private val api =
        booksApi { request ->
            val isList = request.url.encodedPath.endsWith("/books")
            if (isList) listRequests++
            val answer = if (isList) listAnswer else bookAnswer

            gate?.await()

            if (answer == null) respondError(HttpStatusCode.NotFound) else respondJson(answer)
        }

    private fun TestScope.repository() = RoomBookRepository(local, api, ApplicationScope(backgroundScope))

    private suspend fun RoomBookRepository.shelfIds() = shelf.first().books.map { it.id.value }

    @Test
    fun beforeTheFirstLoadTheShelfIsUnknown() =
        runTest {
            assertEquals(Shelf(), repository().shelf.first())
        }

    @Test
    fun aRefreshReplacesTheWholeShelfInTheOrderOfTheBackend() =
        runTest {
            val repository = repository()
            listAnswer = "[${bookJson("old")},${bookJson("b")}]"
            repository.refresh()

            listAnswer = "[${bookJson("new")},${bookJson("b")}]"

            assertTrue(repository.refresh())
            assertEquals(listOf("new", "b"), repository.shelfIds())
            assertEquals(RefreshState.IDLE, repository.refreshState.value)
        }

    @Test
    fun anEmptyShelfIsRemembered() =
        runTest {
            val repository = repository()

            repository.refresh()

            assertEquals(Shelf(isLoaded = true), repository.shelf.first())
        }

    @Test
    fun aFailedRefreshKeepsTheBooks() =
        runTest {
            val repository = repository()
            listAnswer = "[${bookJson("a")}]"
            repository.refresh()

            listAnswer = null

            assertFalse(repository.refresh())
            assertEquals(listOf("a"), repository.shelfIds())
            assertEquals(RefreshState.FAILED, repository.refreshState.value)
        }

    @Test
    fun aFailedWriteIsAFailedRefresh() =
        runTest {
            val repository = repository()
            dao.failWrites = true

            assertFalse(repository.refresh())
            assertEquals(RefreshState.FAILED, repository.refreshState.value)
        }

    @Test
    fun callersAtTheSameTimeShareOneRequest() =
        runTest {
            val repository = repository()
            gate = CompletableDeferred()

            val first = async { repository.refresh() }
            val second = async { repository.refresh() }
            runCurrent()
            assertEquals(RefreshState.RUNNING, repository.refreshState.value)
            gate?.complete(Unit)

            assertTrue(first.await() && second.await())
            assertEquals(1, listRequests)
        }

    @Test
    fun aLateAnswerDoesNotBringBackTheBooksOfTheLastUser() =
        runTest {
            val repository = repository()
            gate = CompletableDeferred()
            listAnswer = "[${bookJson("a")}]"
            val refresh = async { repository.refresh() }
            runCurrent()

            local.clear()
            gate?.complete(Unit)

            assertFalse(refresh.await())
            assertEquals(Shelf(), repository.shelf.first())
            assertEquals(RefreshState.IDLE, repository.refreshState.value)
        }

    @Test
    fun theNextUserDoesNotJoinTheRefreshOfTheLastOne() =
        runTest {
            val repository = repository()
            gate = CompletableDeferred()
            listAnswer = "[${bookJson("last-user")}]"
            val old = async { repository.refresh() }
            runCurrent()

            local.clear()
            listAnswer = "[${bookJson("next-user")}]"
            val new = async { repository.refresh() }
            runCurrent()
            gate?.complete(Unit)
            old.await()

            assertTrue(new.await())
            assertEquals(listOf("next-user"), repository.shelfIds())
        }

    @Test
    fun aLateAnswerForOneBookDoesNotChangeTheBookOfTheNextUser() =
        runTest {
            val repository = repository()
            listAnswer = "[${bookJson("a")}]"
            repository.refresh()
            gate = CompletableDeferred()
            bookAnswer = bookJson("a", title = "Answer for the last user")
            val late = async { repository.refreshBook(BookId("a")) }
            runCurrent()

            local.clear()
            local.write(local.currentGeneration()) { replaceBooks(listOf(entity("a", title = "Book of the next user"))) }
            gate?.complete(Unit)
            late.await()

            assertEquals("Book of the next user", repository.book(BookId("a")).first()?.title)
        }

    @Test
    fun anUnreadableDatabaseShowsAFailureAndIsReadAgainLater() =
        runTest {
            val repository = repository()
            listAnswer = "[${bookJson("a")}]"
            repository.refresh()
            dao.failReads = true
            val shelves = mutableListOf<Shelf>()
            backgroundScope.launch { repository.shelf.toList(shelves) }
            runCurrent()

            assertEquals(listOf(Shelf()), shelves)
            assertEquals(RefreshState.FAILED, repository.refreshState.value)

            dao.failReads = false
            advanceTimeBy(6.seconds)

            assertEquals(listOf("a"), shelves.last().books.map { it.id.value })
        }

    @Test
    fun aDatabaseThatCannotBeClearedIsReplaced() =
        runTest {
            val repository = repository()
            listAnswer = "[${bookJson("last-user")}]"
            repository.refresh()
            dao.failDeletes = true

            local.clear()
            assertEquals(Shelf(), repository.shelf.first())

            listAnswer = "[${bookJson("next-user")}]"
            assertTrue(repository.refresh())
            assertEquals(listOf("next-user"), repository.shelfIds())
        }

    @Test
    fun openScreensMoveOnToTheNewDatabaseAtOnce() =
        runTest {
            val repository = repository()
            dao.failReads = true
            dao.failDeletes = true
            val shelves = mutableListOf<Shelf>()
            backgroundScope.launch { repository.shelf.toList(shelves) }
            runCurrent()

            local.clear()
            listAnswer = "[${bookJson("a")}]"
            repository.refresh()
            runCurrent()

            assertEquals(listOf("a"), shelves.last().books.map { it.id.value })
        }

    @Test
    fun aLateAnswerDoesNotReachTheNewDatabase() =
        runTest {
            val repository = repository()
            gate = CompletableDeferred()
            listAnswer = "[${bookJson("a")}]"
            val refresh = async { repository.refresh() }
            runCurrent()
            dao.failDeletes = true

            local.clear()
            gate?.complete(Unit)

            assertFalse(refresh.await())
            assertEquals(Shelf(), repository.shelf.first())
        }

    @Test
    fun aClearThatFailsOnTheNewDatabaseTooIsReported() =
        runTest {
            dao.failDeletes = true
            daos.failAfterRecreate = true

            assertFails { local.clear() }
        }

    @Test
    fun anUnreadableBookIsNotReportedAsGone() =
        runTest {
            val repository = repository()
            listAnswer = "[${bookJson("a")}]"
            repository.refresh()
            dao.failReads = true
            val books = mutableListOf<Book?>()
            backgroundScope.launch { repository.book(BookId("a")).toList(books) }
            runCurrent()

            assertEquals(emptyList(), books)

            dao.failReads = false
            advanceTimeBy(6.seconds)

            assertEquals(listOf<String?>("a"), books.map { it?.id?.value })
        }

    @Test
    fun refreshingOneBookKeepsItsPlace() =
        runTest {
            val repository = repository()
            listAnswer = "[${bookJson("a")},${bookJson("b")}]"
            repository.refresh()
            bookAnswer = bookJson("b", title = "New title")

            repository.refreshBook(BookId("b"))

            assertEquals(listOf("a", "b"), repository.shelfIds())
            assertEquals("New title", repository.book(BookId("b")).first()?.title)
        }

    @Test
    fun refreshingOneBookNeverAddsIt() =
        runTest {
            val repository = repository()
            repository.refresh()
            bookAnswer = bookJson("catalog-only")

            repository.refreshBook(BookId("catalog-only"))

            assertNull(repository.book(BookId("catalog-only")).first())
        }

    @Test
    fun aBookTheBackendDoesNotFindStaysOnTheShelf() =
        runTest {
            val repository = repository()
            listAnswer = "[${bookJson("a")}]"
            repository.refresh()
            bookAnswer = null

            repository.refreshBook(BookId("a"))

            assertEquals(listOf("a"), repository.shelfIds())
        }

    @Test
    fun theSortOrderSurvivesARefreshButNotAClear() =
        runTest {
            val repository = repository()
            repository.setSortOrder(SortOrder.TITLE)

            repository.refresh()
            assertEquals(SortOrder.TITLE, repository.shelf.first().sortOrder)

            local.clear()
            assertEquals(SortOrder.RECENTLY_ADDED, repository.shelf.first().sortOrder)
        }
}
