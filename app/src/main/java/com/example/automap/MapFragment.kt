package com.example.automap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.mapview.MapView

class MapFragment : Fragment() {

    private var mapView: MapView? = null
    private val viewModel: MapViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_map, container, false)
        mapView = view.findViewById(R.id.mapview)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val users = viewModel.getUsers()

        drawUsersOnMap(users)
    }

    private fun drawUsersOnMap(users: List<com.example.automap.data.model.User>) {
        val map = mapView?.map ?: return
        val mapObjects = map.mapObjects

        mapObjects.clear()

        for (user in users) {
            val placemark = mapObjects.addPlacemark(user.location)
            placemark.setText(user.name)
        }

        if (users.isNotEmpty()) {
            map.move(
                CameraPosition(
                    users[0].location,
                    13.0f, // Зум
                    0.0f,
                    0.0f
                )
            )
        }
    }

    override fun onStart() {
        super.onStart()
        mapView?.onStart()
    }

    override fun onStop() {
        mapView?.onStop()
        super.onStop()
    }
}