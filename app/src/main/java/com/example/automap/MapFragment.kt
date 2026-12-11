package com.example.automap

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.automap.data.model.User
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.IconStyle
import com.yandex.mapkit.map.MapObjectTapListener
import com.yandex.mapkit.mapview.MapView
import com.yandex.runtime.image.ImageProvider
import java.lang.ref.WeakReference

class MapFragment : Fragment() {

    private var mapView: MapView? = null
    private val viewModel: MapViewModel by viewModels()

    private val tapListeners = mutableListOf<MapObjectTapListener>()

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

    private fun drawUsersOnMap(users: List<User>) {
        val map = mapView?.mapWindow?.map ?: return
        val mapObjects = map.mapObjects

        mapObjects.clear()
        tapListeners.clear()

        for (user in users) {
            val placemark = mapObjects.addPlacemark(user.location)

            val avatarBitmap = createAvatarBitmap(user.name)
            placemark.setIcon(ImageProvider.fromBitmap(avatarBitmap))

            val iconStyle = IconStyle().apply {
                scale = 0.5f
                anchor = PointF(0.5f, 0.5f)
            }
            placemark.setIconStyle(iconStyle)

            // Создаем слушатель
            val listener = MapObjectTapListener { _, _ ->
                Toast.makeText(
                    requireContext(),
                    "${user.name} на ${user.carModel}",
                    Toast.LENGTH_SHORT
                ).show()
                true
            }
            tapListeners.add(listener)
            placemark.addTapListener(WeakReference(listener))
        }

        if (users.isNotEmpty()) {
            map.move(
                CameraPosition(
                    users[0].location,
                    12.0f,
                    0.0f,
                    0.0f
                )
            )
        }
    }

    private fun createAvatarBitmap(name: String): Bitmap {
        val size = 100
        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            isAntiAlias = true
            color = "#FF5722".toColorInt()
        }

        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)

        paint.color = Color.WHITE
        paint.textSize = 50f
        paint.textAlign = Paint.Align.CENTER
        val firstLetter = if (name.isNotEmpty()) name.substring(0, 1).uppercase() else "U"

        val yPos = (size / 2f) - ((paint.descent() + paint.ascent()) / 2f)
        canvas.drawText(firstLetter, size / 2f, yPos, paint)

        return bitmap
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