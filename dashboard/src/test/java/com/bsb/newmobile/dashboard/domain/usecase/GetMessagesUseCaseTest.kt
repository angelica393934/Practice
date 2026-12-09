package com.bsb.newmobile.dashboard.domain.usecase

import androidx.paging.PagingData
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

class GetMessagesUseCaseTest {

    private val repository: DashboardRepository = mockk()
    private lateinit var useCase: GetMessagesUseCaseImpl

    @Before
    fun setUp() {
        useCase = GetMessagesUseCaseImpl(repository)
    }

    @Test
    fun `when invoke called then delegates to repository getNotifications`() {
        // Given
        val expectedFlow = flowOf(PagingData.empty<NotificationItem>())
        every {
            repository.getNotifications(filter = "TRANSACTION", pageSize = 20)
        } returns expectedFlow

        // When
        val result = useCase(filter = "TRANSACTION", pageSize = 20)

        // Then
        assertSame(expectedFlow, result)
        verify(exactly = 1) {
            repository.getNotifications(filter = "TRANSACTION", pageSize = 20)
        }
    }
}

