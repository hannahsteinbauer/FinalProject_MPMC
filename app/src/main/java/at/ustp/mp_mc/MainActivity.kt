package at.ustp.mp_mc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import at.ustp.mp_mc.common.theme.MPMCArtelierTheme
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- API (V&A museum) ---
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val vamRetrofit = Retrofit.Builder()
            .baseUrl("https://api.vam.ac.uk/v2/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val artRepo = ArtRepo(vamRetrofit.create(VamApi::class.java))

        // --- Folder database (one single instance for the whole app) ---
        val folderRepo = FolderRepo(FolderDbProvider.get(this).folderDao())

        val vmFactory = MainViewModel.Companion.Factory(artRepo, folderRepo)

        enableEdgeToEdge()
        setContent {
            MPMCArtelierTheme {
                MainScreen(vmFactory = vmFactory)
            }
        }
    }
}
