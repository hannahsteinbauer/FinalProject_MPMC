package at.ustp.mp_mc

import android.util.Log
import kotlin.random.Random

class ArtRepo(
    val vamApi: VamApi
) {
    fun fromDto(dto: VamRecordSummary): Art {
        return Art(
            id = dto.systemNumber.removePrefix("O").toIntOrNull() ?: 0,
            title = dto.primaryTitle?.takeIf { it.isNotBlank() } ?: dto.objectType ?: "Untitled",
            date = epochsFromDate(dto.primaryDate),
            artist = dto.primaryMaker?.name ?: "None",
            imageUrl = dto.primaryImageId?.let { iiifUrl(it) }
        )
    }

    suspend fun getRandomArt(query: String = "painting"): Art? {
        return try {
            val page = Random.nextInt(1, 2000)
            val response = vamApi.search(query = query, page = page, pageSize = 1)
            if (!response.isSuccessful) return null
            response.body()?.records?.firstOrNull()?.let { fromDto(it) }
        } catch (e: Exception) {
            Log.e("ArtRepo", "random failed: ${e::class.java.simpleName}: ${e.message}")
            null
        }
    }


    private fun epochsFromDate(date: String?): List<ArtEpochs> {
        val year = date?.let { Regex("""\d{4}""").find(it)?.value?.toIntOrNull() }
            ?: return emptyList()

        return listOf(
            when {
                year < 1400 -> ArtEpochs.MEDIEVAL
                year < 1600 -> ArtEpochs.RENAISSANCE
                year < 1750 -> ArtEpochs.BAROQUE
                year < 1850 -> ArtEpochs.ROMANTICISM
                year < 1950 -> ArtEpochs.MODERN
                else -> ArtEpochs.CONTEMPORARY
            }
        )
    }
}