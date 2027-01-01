package br.dev.singular.overview.data.network.source

import br.dev.singular.overview.data.network.response.ErrorResponse
import com.haroldadmin.cnradapter.NetworkResponse
import io.mockk.mockk
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import org.amshove.kluent.shouldBeEqualTo
import org.amshove.kluent.shouldBeInstanceOf
import org.junit.Test

class HelpersTest {

    @Test
    fun `responseToResult should return Success when NetworkResponse is Success`() {
        val response = mockk<NetworkResponse.Success<String, ErrorResponse>>()
        io.mockk.every { response.body } returns "Data"
        val result = responseToResult(response)
        result shouldBeInstanceOf DataResult.Success::class
    }

    @Test
    fun `responseToResult should return Error when NetworkResponse is ServerError`() {
        val response = mockk<NetworkResponse.ServerError<String, ErrorResponse>>()
        val result = responseToResult(response)
        result shouldBeInstanceOf DataResult.Error::class
    }

    @Test
    fun `responseToResult should return Error when NetworkResponse is NetworkError`() {
        val response = mockk<NetworkResponse.NetworkError<String, ErrorResponse>>()
        val result = responseToResult(response)
        result shouldBeInstanceOf DataResult.Error::class
    }

    @Test
    fun `responseToResult should return Error when NetworkResponse is UnknownError`() {
        val response = mockk<NetworkResponse.UnknownError<String, ErrorResponse>>()
        val result = responseToResult(response)
        result shouldBeInstanceOf DataResult.Error::class
    }

    @Test
    fun `zipDataResults should return transformed result when both succeed`() = runTest {
        // act
        val result = zipDataResults(
            first = { DataResult.Success("Show") },
            second = { DataResult.Success(3) },
        ) { title, seasons -> "$title ($seasons)" }

        // assert
        result shouldBeEqualTo "Show (3)"
    }

    @Test
    fun `zipDataResults should return null and cancel second when first returns Error`() = runTest {
        // arrange
        var secondCancelled = false

        // act
        val result = zipDataResults<String, Int, String>(
            first = { DataResult.Error() },
            second = {
                try {
                    awaitCancellation()
                } finally {
                    secondCancelled = true
                }
            },
        ) { title, seasons -> "$title ($seasons)" }

        // assert
        result shouldBeEqualTo null
        secondCancelled shouldBeEqualTo true
    }

    @Test
    fun `zipDataResults should return null when second returns Error`() = runTest {
        // act
        val result = zipDataResults<String, Int, String>(
            first = { DataResult.Success("Show") },
            second = { DataResult.Error() },
        ) { title, seasons -> "$title ($seasons)" }

        // assert
        result shouldBeEqualTo null
    }
}
