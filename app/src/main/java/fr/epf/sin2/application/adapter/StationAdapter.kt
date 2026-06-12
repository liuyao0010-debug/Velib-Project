package fr.epf.sin2.application.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import fr.epf.sin2.application.R
import fr.epf.sin2.application.model.Station

class StationAdapter(
    private var stations: List<Station>,
    private var favoriteIds: Set<String>,
    private val onClick: (Station) -> Unit,
    private val onFavorite: (Station, Boolean) -> Unit
) : RecyclerView.Adapter<StationAdapter.ViewHolder>() {

    private var allStations: List<Station> = stations
    private var currentFavorites: Set<String> = favoriteIds

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val name: TextView = view.findViewById(R.id.stationName)
        val bikesText: TextView = view.findViewById(R.id.bikesText)
        val docksText: TextView = view.findViewById(R.id.docksText)
        val favBtn: ImageButton = view.findViewById(R.id.favButton)

        init {
            view.setOnClickListener {
                val pos = adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onClick(stations[pos])
                }
            }

            favBtn.setOnClickListener { v ->
                val pos = adapterPosition
                if (pos == RecyclerView.NO_POSITION) return@setOnClickListener

                val station = stations[pos]
                val isFav = currentFavorites.contains(station.station_id)

                onFavorite(station, isFav)

                v.animate()
                    .scaleX(1.3f)
                    .scaleY(1.3f)
                    .setDuration(120)
                    .withEndAction {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                    }
                    .start()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_station, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val station = stations[position]
        val isFav = currentFavorites.contains(station.station_id)

        holder.name.text = station.name
        holder.bikesText.text = "🚲 ${station.availableBikes}"
        holder.docksText.text = "🔌 ${station.availableDocks}"

        holder.favBtn.setImageResource(
            if (isFav) android.R.drawable.btn_star_big_on
            else android.R.drawable.btn_star_big_off
        )
    }

    override fun getItemCount(): Int = stations.size

    fun setData(newList: List<Station>, newFavorites: Set<String>) {
        allStations = newList
        currentFavorites = newFavorites
        stations = newList
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        stations = if (query.isEmpty()) {
            allStations
        } else {
            allStations.filter { it.name.contains(query, ignoreCase = true) }
        }
        notifyDataSetChanged()
    }

    fun updateData(newList: List<Station>, newFavorites: Set<String>) {
        allStations = newList
        currentFavorites = newFavorites
        stations = newList
        notifyDataSetChanged()
    }
}