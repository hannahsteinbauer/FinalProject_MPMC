package at.ustp.mp_mc

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface VamApi {
    @GET("objects/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("images_exist") imagesExist: Int = 1
    ): Response<ArtSearchObjects>


    @GET("museumobject/{systemNumber}")
    suspend fun getObject(
        @Path("systemNumber") systemNumber: String
    ): Response<ArtResponseObjects>
}


data class ArtSearchObjects(
    val info: VamInfo?,
    val records: List<VamRecordSummary> = emptyList()
)

data class VamInfo(
    @SerializedName("record_count") val recordCount: Int?,
    val page: Int?,
    @SerializedName("page_size") val pageSize: Int?
)

data class VamRecordSummary(
    val systemNumber: String,
    val accessionNumber: String?,
    val objectType: String?,
    @SerializedName("_primaryTitle") val primaryTitle: String?,
    @SerializedName("_primaryPlace") val primaryPlace: String?,
    @SerializedName("_primaryDate") val primaryDate: String?,
    @SerializedName("_primaryMaker") val primaryMaker: VamMaker?,
    @SerializedName("_primaryImageId") val primaryImageId: String?
)

data class VamMaker(
    val name: String?,
    val association: String?
)


data class ArtResponseObjects(
    val record: VamRecordDetail?
)

data class VamRecordDetail(
    val systemNumber: String,
    val objectType: String?,
    val titles: List<VamTitle> = emptyList(),
    val summaryDescription: String?,
    val physicalDescription: String?,
    val briefDescription: String?
)

data class VamTitle(
    val title: String?,
    val type: String?
)