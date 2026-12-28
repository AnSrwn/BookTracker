package com.sauerwein.booktracker.app

import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.auth.models.Account
import com.sauerwein.booktracker.core.auth.models.AuthResult
import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.models.SignInKind
import com.sauerwein.booktracker.core.auth.models.SignInRequest
import com.sauerwein.booktracker.core.auth.usecases.ObserveSessionUseCase
import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.models.AddResult
import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.PrivateBookDraft
import com.sauerwein.booktracker.core.book.models.RefreshState
import com.sauerwein.booktracker.core.book.models.SaveResult
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.models.SortOrder
import com.sauerwein.booktracker.core.book.usecases.RefreshBooksUseCase
import com.sauerwein.booktracker.data.ApplicationScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class BookRefreshTriggerTest {
    private val signedIn = SessionState.SignedIn(Account("Jamie Reader", "jamie@example.com"))
    private val auth = FakeAuthRepository()
    private val books = FakeBookRepository()

    private fun TestScope.trigger() =
        BookRefreshTrigger(ObserveSessionUseCase(auth), RefreshBooksUseCase(books), ApplicationScope(backgroundScope)).also {
            it.start()
            runCurrent()
        }

    @Test
    fun refreshesAtStartOnceTheStoredSessionIsRead() =
        runTest {
            trigger()
            assertEquals(0, books.refreshes)

            auth.session.value = signedIn
            runCurrent()

            assertEquals(1, books.refreshes)
        }

    @Test
    fun refreshesAfterEverySignIn() =
        runTest {
            auth.session.value = signedIn
            trigger()

            auth.session.value = SessionState.SignedOut
            runCurrent()
            auth.session.value = signedIn
            runCurrent()

            assertEquals(2, books.refreshes)
        }

    @Test
    fun refreshesWhenTheAppComesBack() =
        runTest {
            auth.session.value = signedIn
            val trigger = trigger()

            trigger.onForeground()
            runCurrent()

            assertEquals(2, books.refreshes)
        }

    @Test
    fun doesNothingWhileSignedOut() =
        runTest {
            auth.session.value = SessionState.SignedOut
            val trigger = trigger()

            trigger.onForeground()
            runCurrent()

            assertEquals(0, books.refreshes)
        }

    private class FakeAuthRepository : AuthRepository {
        override val session = MutableStateFlow<SessionState>(SessionState.Loading)

        override suspend fun startSignIn(kind: SignInKind): SignInRequest = error("Not used")

        override suspend fun finishSignIn(redirectUri: String): AuthResult = error("Not used")

        override suspend fun signOut() = error("Not used")
    }

    private class FakeBookRepository : BookRepository {
        var refreshes = 0

        override val shelf: Flow<Shelf> = flowOf(Shelf())

        override val refreshState = MutableStateFlow(RefreshState.IDLE)

        override fun book(id: BookId): Flow<Book?> = flowOf(null)

        override suspend fun refresh(): Boolean {
            refreshes++
            return true
        }

        override suspend fun refreshBook(id: BookId) = error("Not used")

        override suspend fun setSortOrder(order: SortOrder) = error("Not used")

        override suspend fun addCatalogBook(hitId: String): AddResult = error("Not used")

        override suspend fun createPrivateBook(draft: PrivateBookDraft): SaveResult = error("Not used")
    }
}
