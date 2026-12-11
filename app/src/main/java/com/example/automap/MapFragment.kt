package com.example.automap

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.automap.data.model.Activity
import com.example.automap.data.model.User
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.IconStyle
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.map.MapObjectTapListener
import com.yandex.mapkit.mapview.MapView
import com.yandex.runtime.image.ImageProvider
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference

class MapFragment : Fragment() {

    private var mapView: MapView? = null
    private val viewModel: MapViewModel by viewModels()

    private val tapListeners = mutableListOf<MapObjectTapListener>()
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            getCurrentLocation()
        } else {
            moveCameraToDefault()
        }
    }

    private val inputListener = object : InputListener {
        override fun onMapTap(map: com.yandex.mapkit.map.Map, point: Point) {}
        override fun onMapLongTap(map: com.yandex.mapkit.map.Map, point: Point) {
            showAddActivityDialog(point)
        }
    }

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

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        mapView?.mapWindow?.map?.addInputListener(WeakReference(inputListener))

        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fabAddActivity)
        fabAdd.setOnClickListener {
            showAddActivityDialog(null)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.activitiesFlow.collect { activities ->
                    refreshMap(activities)
                }
            }
        }

        checkLocationPermission()
    }

    private fun refreshMap(activities: List<Activity>) {
        val users = viewModel.getUsers()

        mapView?.mapWindow?.map?.mapObjects?.clear()
        tapListeners.clear()

        drawUsersOnMap(users)
        drawActivitiesOnMap(activities)
    }

    private fun showAddActivityDialog(point: Point?) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Создать активность")

        val container = LinearLayout(requireContext())
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(50, 20, 50, 20)

        val etTitle = EditText(requireContext())
        etTitle.hint = "Название (например, Сходка)"
        container.addView(etTitle)

        val etDesc = EditText(requireContext())
        etDesc.hint = "Описание"
        container.addView(etDesc)

        builder.setView(container)

        builder.setPositiveButton("Создать") { _, _ ->
            val title = etTitle.text.toString()
            val desc = etDesc.text.toString()

            if (title.isNotBlank()) {
                val targetPoint = point ?: mapView?.mapWindow?.map?.cameraPosition?.target ?: return@setPositiveButton

                val newActivity = Activity(
                    id = System.currentTimeMillis().toString(),
                    title = title,
                    description = desc,
                    location = targetPoint
                )

                viewModel.addActivity(newActivity)
            }
        }
        builder.setNegativeButton("Отмена", null)
        builder.show()
    }

    private fun checkLocationPermission() {
        val fineLocation = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseLocation = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION)

        if (fineLocation == PackageManager.PERMISSION_GRANTED || coarseLocation == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation()
        } else {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val userPoint = Point(location.latitude, location.longitude)
                mapView?.mapWindow?.map?.move(
                    CameraPosition(userPoint, 15.0f, 0.0f, 0.0f)
                )
                addMyLocationPlacemark(userPoint)
            } else {
                moveCameraToDefault()
            }
        }.addOnFailureListener {
            moveCameraToDefault()
        }
    }

    private fun moveCameraToDefault() {
        val users = viewModel.getUsers()
        if (users.isNotEmpty()) {
            mapView?.mapWindow?.map?.move(
                CameraPosition(users[0].location, 12.0f, 0.0f, 0.0f)
            )
        }
    }

    private fun addMyLocationPlacemark(point: Point) {
        val map = mapView?.mapWindow?.map ?: return
        val size = 120
        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            isAntiAlias = true
            color = "#2196F3".toColorInt()
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 8f
        paint.color = Color.WHITE
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - 4f, paint)

        val myPlacemark = map.mapObjects.addPlacemark(point)
        myPlacemark.setIcon(ImageProvider.fromBitmap(bitmap))
        myPlacemark.setIconStyle(IconStyle().apply {
            scale = 0.4f
            anchor = PointF(0.5f, 0.5f)
        })
    }

    private fun drawUsersOnMap(users: List<User>) {
        val map = mapView?.mapWindow?.map ?: return
        val mapObjects = map.mapObjects

        for (user in users) {
            val placemark = mapObjects.addPlacemark(user.location)

            val avatarBitmap = createAvatarBitmap(user.name)
            placemark.setIcon(ImageProvider.fromBitmap(avatarBitmap))

            val iconStyle = IconStyle().apply {
                scale = 0.5f
                anchor = PointF(0.5f, 0.5f)
            }
            placemark.setIconStyle(iconStyle)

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
    }

    private fun drawActivitiesOnMap(activities: List<Activity>) {
        val map = mapView?.mapWindow?.map ?: return
        val mapObjects = map.mapObjects

        for (activity in activities) {
            val placemark = mapObjects.addPlacemark(activity.location)

            val activityBitmap = createActivityBitmap()
            placemark.setIcon(ImageProvider.fromBitmap(activityBitmap))

            val iconStyle = IconStyle().apply {
                scale = 0.8f
                anchor = PointF(0.5f, 0.5f)
            }
            placemark.setIconStyle(iconStyle)

            val listener = MapObjectTapListener { _, _ ->
                Toast.makeText(
                    requireContext(),
                    "${activity.title}\n${activity.description}",
                    Toast.LENGTH_LONG
                ).show()
                true
            }
            tapListeners.add(listener)
            placemark.addTapListener(WeakReference(listener))
        }
    }

    private fun createActivityBitmap(): Bitmap {
        val size = 100
        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            isAntiAlias = true
            color = "#E91E63".toColorInt()
        }

        canvas.save()
        canvas.rotate(45f, size / 2f, size / 2f)
        canvas.drawRect(
            size / 2f - 25f, size / 2f - 25f,
            size / 2f + 25f, size / 2f + 25f,
            paint
        )
        canvas.restore()

        paint.color = Color.WHITE
        paint.textSize = 50f
        paint.textAlign = Paint.Align.CENTER
        val yPos = (size / 2f) - ((paint.descent() + paint.ascent()) / 2f)
        canvas.drawText("!", size / 2f, yPos, paint)

        return bitmap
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
        super.onStop()
        mapView?.onStop()
    }
}