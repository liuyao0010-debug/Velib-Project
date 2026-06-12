package fr.epf.sin2.application.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import fr.epf.sin2.application.R
import fr.epf.sin2.application.api.RetrofitInstance
import fr.epf.sin2.application.db.AppDatabase
import fr.epf.sin2.application.db.FavoriteStation
import kotlinx.coroutines.launch

class StationDetailActivity : AppCompatActivity() {

    private lateinit var nameText: TextView
    private lateinit var bikesText: TextView
    private lateinit var docksText: TextView
    private lateinit var capacityText: TextView
    private lateinit var updateTimeText: TextView
    private lateinit var favButton: ImageButton
    private lateinit var navigateButton: Button

    private var stationId: String = ""
    private var stationName: String = ""
    private var stationLat: Double = 0.0
    private var stationLon: Double = 0.0
    private var stationCapacity: Int = 0
    private var isFavorite: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_station_detail)

        nameText = findViewById(R.id.nameText)
        bikesText = findViewById(R.id.bikesText)
        docksText = findViewById(R.id.docksText)
        capacityText = findViewById(R.id.capacityText)
        updateTimeText = findViewById(R.id.updateTimeText)
        favButton = findViewById(R.id.favButton)
        navigateButton = findViewById(R.id.navigateButton)

        stationId = intent.getStringExtra("station_id") ?: ""
        stationName = intent.getStringExtra("name") ?: ""
        stationLat = intent.getDoubleExtra("lat", 0.0)
        stationLon = intent.getDoubleExtra("lon", 0.0)
        stationCapacity = intent.getIntExtra("capacity", 0)

        nameText.text = stationName
        capacityText.text = "Capacité: $stationCapacity places"

        loadStationStatus()

        favButton.setOnClickListener {
            android.util.Log.d("StationDetail", "Fav button clicked")
            toggleFavorite()
        }

        navigateButton.setOnClickListener {
            openNavigation()
        }
    }

    override fun onResume() {
        super.onResume()
        checkFavoriteStatus()
    }

    private fun loadStationStatus() {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getStatus()
                val statusList = response.body()?.data?.stations ?: emptyList()
                val status = statusList.find { it.station_id == stationId }

                if (status != null) {
                    bikesText.text = "Vélos disponibles: ${status.num_bikes_available}"
                    docksText.text = "Places disponibles: ${status.num_docks_available}"
                    updateTimeText.text = "Dernière mise à jour: À l'instant"

                    when {
                        status.num_bikes_available >= 10 -> {
                            bikesText.setTextColor(getColor(android.R.color.holo_green_dark))
                        }
                        status.num_bikes_available >= 3 -> {
                            bikesText.setTextColor(getColor(android.R.color.holo_orange_dark))
                        }
                        else -> {
                            bikesText.setTextColor(getColor(android.R.color.holo_red_dark))
                        }
                    }
                } else {
                    bikesText.text = "Vélos: Données indisponibles"
                    docksText.text = "Places: Données indisponibles"
                    updateTimeText.text = "Mise à jour: Indisponible"
                }
            } catch (e: Exception) {
                bikesText.text = "Vélos: Chargement échoué"
                docksText.text = "Places: Chargement échoué"
                updateTimeText.text = "Mise à jour: Erreur réseau"
                Toast.makeText(this@StationDetailActivity, "Échec du chargement: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkFavoriteStatus() {
        lifecycleScope.launch {
            try {
                val dao = AppDatabase.getDatabase(this@StationDetailActivity).favoriteDao()
                isFavorite = dao.isFavorite(stationId)
                android.util.Log.d("StationDetail", "checkFavoriteStatus: $stationName, isFavorite=$isFavorite")
                updateFavoriteIcon()
            } catch (e: Exception) {
                android.util.Log.e("StationDetail", "Error checking favorite: ${e.message}")
            }
        }
    }

    private fun toggleFavorite() {
        android.util.Log.d("StationDetail", "toggleFavorite called, isFavorite=$isFavorite")

        lifecycleScope.launch {
            try {
                val dao = AppDatabase.getDatabase(this@StationDetailActivity).favoriteDao()

                if (isFavorite) {
                    val fav = FavoriteStation(
                        stationId = stationId,
                        name = stationName,
                        lat = stationLat,
                        lon = stationLon,
                        capacity = stationCapacity
                    )
                    dao.delete(fav)
                    isFavorite = false
                    Snackbar.make(findViewById(android.R.id.content), "Retiré des favoris", Snackbar.LENGTH_SHORT).show()
                    android.util.Log.d("StationDetail", "Removed from favorites")
                } else {
                    val currentBikes = bikesText.text.toString().replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
                    val currentDocks = docksText.text.toString().replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0

                    android.util.Log.d("StationDetail", "Adding favorite - Bikes: $currentBikes, Docks: $currentDocks")

                    val fav = FavoriteStation(
                        stationId = stationId,
                        name = stationName,
                        lat = stationLat,
                        lon = stationLon,
                        capacity = stationCapacity,
                        cachedAvailableBikes = currentBikes,
                        cachedAvailableDocks = currentDocks
                    )
                    dao.insert(fav)
                    isFavorite = true
                    Snackbar.make(findViewById(android.R.id.content), "Ajouté aux favoris", Snackbar.LENGTH_SHORT).show()
                    android.util.Log.d("StationDetail", "Added to favorites")
                }
                updateFavoriteIcon()
            } catch (e: Exception) {
                android.util.Log.e("StationDetail", "Error toggling favorite: ${e.message}")
            }
        }
    }

    private fun updateFavoriteIcon() {
        favButton.setImageResource(
            if (isFavorite) android.R.drawable.btn_star_big_on
            else android.R.drawable.btn_star_big_off
        )
    }

    private fun openNavigation() {
        val gmmIntentUri = Uri.parse("google.navigation:q=$stationLat,$stationLon&mode=w")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
        mapIntent.setPackage("com.google.android.apps.maps")

        if (mapIntent.resolveActivity(packageManager) != null) {
            startActivity(mapIntent)
        } else {
            val webUri = Uri.parse("https://maps.google.com/maps?q=$stationLat,$stationLon")
            val webIntent = Intent(Intent.ACTION_VIEW, webUri)
            startActivity(webIntent)
        }
    }
}