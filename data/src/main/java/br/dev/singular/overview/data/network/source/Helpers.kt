package br.dev.singular.overview.data.network.source

import br.dev.singular.overview.data.network.response.ErrorResponse
import com.haroldadmin.cnradapter.NetworkResponse
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

sealed class DataResult<T> {
    data class Success<T>(val data: T) : DataResult<T>()
    class Error<T> : DataResult<T>()
}

internal fun <T : Any> responseToResult(
    response: NetworkResponse<T, ErrorResponse>
) = when (response) {
    is NetworkResponse.Success -> DataResult.Success(data = response.body)
    is NetworkResponse.ServerError -> DataResult.Error()
    is NetworkResponse.NetworkError -> DataResult.Error()
    is NetworkResponse.UnknownError -> DataResult.Error()
}

internal suspend fun <A, B, R> zipDataResults(
    first: suspend () -> DataResult<A>,
    second: suspend () -> DataResult<B>,
    transform: (A, B) -> R,
): R? = coroutineScope {
    val firstDeferred = async { first() }
    val secondDeferred = async { second() }

    val firstData = when (val response = firstDeferred.await()) {
        is DataResult.Success -> response.data
        is DataResult.Error -> {
            secondDeferred.cancel()
            return@coroutineScope null
        }
    }
    val secondData = when (val response = secondDeferred.await()) {
        is DataResult.Success -> response.data
        is DataResult.Error -> return@coroutineScope null
    }

    transform(firstData, secondData)
}
