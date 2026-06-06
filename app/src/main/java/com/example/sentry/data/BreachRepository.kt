package com.example.sentry.data

import com.example.sentry.data.local.BreachCheckDao
import com.example.sentry.data.local.BreachCheckEntity
import com.example.sentry.data.local.newBreachCheck
import com.example.sentry.data.network.XposedOrNotApi
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

class BreachRepository(
    private val api: XposedOrNotApi,
    private val dao: BreachCheckDao
) {

    fun observeHistory(): Flow<List<BreachCheckEntity>> = dao.observeAll()

    suspend fun findCached(email: String): BreachCheckEntity? = dao.findByEmail(email)

    suspend fun delete(email: String) = dao.deleteByEmail(email)

    suspend fun clearHistory() = dao.clear()

    suspend fun checkEmail(email: String): BreachResult {
        return try {
            val response = api.checkEmail(email)
            val breaches = response.breaches?.flatten().orEmpty()
            dao.upsert(newBreachCheck(email, breaches))
            if (breaches.isEmpty()) BreachResult.Clean
            else BreachResult.Found(breaches)
        } catch (e: HttpException) {
            if (e.code() == 404) {
                dao.upsert(newBreachCheck(email, emptyList()))
                BreachResult.Clean
            } else {
                BreachResult.Error("Server-Fehler (${e.code()})")
            }
        } catch (e: IOException) {
            BreachResult.Error("Keine Internetverbindung")
        } catch (e: Exception) {
            BreachResult.Error(e.message ?: "Unbekannter Fehler")
        }
    }
}
