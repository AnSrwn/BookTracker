package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.models.AddResult
import com.sauerwein.booktracker.core.book.models.BookField
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.PrivateBookDraft
import com.sauerwein.booktracker.core.book.models.SaveResult
import com.sauerwein.booktracker.data.ApplicationScope
import com.sauerwein.booktracker.data.auth.respondJson
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RoomBookRepositoryWriteTest {
    private val dao = FakeBookDao()
    private val local = BookLocalDataSource(FakeBookDaoProvider(dao))

    private val requests = mutableListOf<HttpRequestData>()

    /** Answers every POST; GET /books answers [listAnswer]. */
    private var postAnswer: suspend io.ktor.client.engine.mock.MockRequestHandleScope.() -> io.ktor.client.request.HttpResponseData = {
        respondJson(bookJson("new"), HttpStatusCode.Created)
    }
    private var listAnswer = "[]"
    private var gate: CompletableDeferred<Unit>? = null

    /** Holds only the answer to GET /books. */
    private var listGate: CompletableDeferred<Unit>? = null

    private val api =
        booksApi { request ->
            requests += request
            gate?.await()
            if (request.method == HttpMethod.Post) postAnswer() else respondJson(listAnswer.also { listGate?.await() })
        }

    private fun TestScope.repository() = RoomBookRepository(local, api, ApplicationScope(backgroundScope))

    private suspend fun RoomBookRepository.shelfIds() = shelf.first().books.map { it.id.value }

    @Test
    fun anAddedBookGoesOnTopOfTheShelf() =
        runTest {
            val repository = repository()
            listAnswer = "[${bookJson("a")},${bookJson("b")}]"
            repository.refresh()

            val result = repository.addCatalogBook("h2.payload.tag")

            assertEquals(BookId("new"), (result as AddResult.Added).book.id)
            assertEquals(listOf("new", "a", "b"), repository.shelfIds())
            assertEquals("/api/v1/books/catalog/h2.payload.tag", requests.last().url.encodedPath)
        }

    @Test
    fun aRefreshThatStartedBeforeAnAddKeepsTheNewBook() =
        runTest {
            val repository = repository()
            listAnswer = "[${bookJson("a")}]"
            listGate = CompletableDeferred()
            val refresh = async { repository.refresh() }
            runCurrent()

            repository.addCatalogBook("id")
            listGate?.complete(Unit)
            refresh.await()

            assertEquals(listOf("new", "a"), repository.shelfIds())
        }

    @Test
    fun aBookAddedBeforeTheFirstLoadIsStoredButTheShelfStaysUnloaded() =
        runTest {
            val repository = repository()

            repository.addCatalogBook("id")

            assertEquals(false, repository.shelf.first().isLoaded)
            assertEquals(
                "new",
                repository
                    .book(BookId("new"))
                    .first()
                    ?.id
                    ?.value,
            )
        }

    @Test
    fun theAddAnswersMeanWhatTheBackendSays() =
        runTest {
            val repository = repository()

            postAnswer = { respondError(HttpStatusCode.NotFound) }
            assertEquals(AddResult.NotAddable, repository.addCatalogBook("id"))

            postAnswer = { respondError(HttpStatusCode.ServiceUnavailable) }
            assertEquals(AddResult.Failed, repository.addCatalogBook("id"))

            postAnswer = { throw IOException("offline") }
            assertEquals(AddResult.NoConnection, repository.addCatalogBook("id"))
        }

    @Test
    fun aBookThatIsAlreadyAddedLoadsTheShelfAgain() =
        runTest {
            val repository = repository()
            postAnswer = { respondJson("""{"code":"AlreadyInLibrary"}""", HttpStatusCode.Conflict) }
            listAnswer = "[${bookJson("elsewhere")}]"

            assertEquals(AddResult.AlreadyOnShelf, repository.addCatalogBook("id"))

            // The refresh runs in the background, and the mock engine answers on its own thread
            val shelf = repository.shelf.first { it.isLoaded }
            assertEquals(listOf("elsewhere"), shelf.books.map { it.id.value })
        }

    @Test
    fun anAnswerAfterASignOutIsNotStored() =
        runTest {
            val repository = repository()
            gate = CompletableDeferred()
            val add = async { repository.addCatalogBook("id") }
            runCurrent()

            local.clear()
            gate?.complete(Unit)
            add.await()

            assertNull(repository.book(BookId("new")).first())
        }

    @Test
    fun aSavedPrivateBookGoesOnTopAndSendsOnlyWhatIsSet() =
        runTest {
            val repository = repository()
            listAnswer = "[${bookJson("a")}]"
            repository.refresh()

            val result = repository.createPrivateBook(PrivateBookDraft(title = "Family recipes", pageCount = 120))

            assertEquals(BookId("new"), (result as SaveResult.Saved).book.id)
            assertEquals(listOf("new", "a"), repository.shelfIds())

            val body = (requests.last().body as TextContent).text
            assertEquals("/api/v1/books/private", requests.last().url.encodedPath)
            assertEquals("""{"title":"Family recipes","pageCount":120}""", body)
        }

    @Test
    fun rejectedFieldsAreNamed() =
        runTest {
            postAnswer = {
                respondJson(
                    """{"status":400,"errors":[{"field":"isbn","code":"Isbn"},{"field":"authors[0]","code":"NotBlank"}]}""",
                    HttpStatusCode.BadRequest,
                )
            }

            val result = repository().createPrivateBook(PrivateBookDraft(title = "x"))

            assertEquals(SaveResult.Invalid(setOf(BookField.ISBN, BookField.AUTHORS)), result)
        }

    @Test
    fun otherSaveFailuresAreNotFieldErrors() =
        runTest {
            val repository = repository()

            postAnswer = { respondError(HttpStatusCode.BadRequest) }
            assertEquals(SaveResult.Failed, repository.createPrivateBook(PrivateBookDraft(title = "x")))

            postAnswer = { throw IOException("offline") }
            assertEquals(SaveResult.NoConnection, repository.createPrivateBook(PrivateBookDraft(title = "x")))
        }
}
