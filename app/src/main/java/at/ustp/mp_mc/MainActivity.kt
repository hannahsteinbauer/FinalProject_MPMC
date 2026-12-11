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

        // Instantiate dependencies
        val db = newAppDatabase(this)

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val vamRetrofit = Retrofit.Builder()
            .baseUrl("https://api.vam.ac.uk/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val vamApi = vamRetrofit.create(VamApi::class.java)

        val artRepo = ArtRepo(vamApi)

        val favouriteRepo = FavouriteRepo(db.favorites())
        val mainVmFactory = MainViewModel.Companion.Factory(favouriteRepo, artRepo)

        enableEdgeToEdge()
        setContent {
            MPMCArtelierTheme() {
                MainScreen(vmFactory = mainVmFactory)
            }
        }


    }
}