package at.ustp.mp_mc

import kotlin.collections.emptyList

enum class ArtEpochs {
    MEDIEVAL, RENAISSANCE, BAROQUE, ROMANTICISM, MODERN, CONTEMPORARY
}

data class Art(
    val id: Int = 0,
    val title: String,
    val date: List<ArtEpochs>,
    val artist: String,
    val imageUrl: String? = null
)


private const val IIIF = "https://framemark.vam.ac.uk/collections/%s/full/!%d,%d/0/default.jpg"
fun iiifUrl(imageId: String, size: Int = 400) = IIIF.format(imageId, size, size)

fun epochsFromDate(date: String?): List<ArtEpochs> {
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

fun VamRecordSummary.toArtwork() = Art(
    id = systemNumber.removePrefix("O").toIntOrNull() ?: 0,
    title = primaryTitle?.takeIf { it.isNotBlank() } ?: objectType ?: "Untitled",
    artist = primaryMaker?.name ?: "Unknown",
    date = epochsFromDate(primaryDate),
    imageUrl = primaryImageId?.let { iiifUrl(it) }
)

data class Favourite (
    val id: Int,
    val art: Art
)