package com.example.ola_map_view_flutter

import android.content.Context
import android.graphics.Color
import android.view.View
import android.widget.FrameLayout
import com.ola.mapsdk.view.OlaMapView
import com.ola.mapsdk.view.OlaMap
import com.ola.mapsdk.view.Marker
import com.ola.mapsdk.view.Polyline
import com.ola.mapsdk.view.Circle
import com.ola.mapsdk.view.Polygon
import com.ola.mapsdk.view.BezierCurve
import com.ola.mapsdk.interfaces.OlaMapCallback
import com.ola.mapsdk.camera.MapControlSettings
import com.ola.mapsdk.model.OlaLatLng
import com.ola.mapsdk.model.OlaMarkerOptions
import com.ola.mapsdk.model.OlaPolylineOptions
import com.ola.mapsdk.model.OlaCircleOptions
import com.ola.mapsdk.model.OlaPolygonOptions
import com.ola.mapsdk.model.BezierCurveOptions
import io.flutter.plugin.platform.PlatformView

class OlaMapPlatformView(
    context: Context,
    private val id: Int,
    creationParams: Map<String, Any?>?
) : PlatformView {
    private val mapView: OlaMapView = OlaMapView(context)
    private var olaMap: OlaMap? = null
    private val markers = mutableMapOf<String, Marker>()
    private val polylines = mutableMapOf<String, Polyline>()
    private val circles = mutableMapOf<String, Circle>()
    private val polygons = mutableMapOf<String, Polygon>()
    private val bezierCurves = mutableMapOf<String, BezierCurve>()
    private val clusteredMarkers = mutableMapOf<String, Any>()

    companion object {
        private val mapInstances = mutableMapOf<Int, OlaMapPlatformView>()

        fun getInstance(id: Int): OlaMapPlatformView? = mapInstances[id]
    }

    init {
        mapInstances[id] = this
        
        // Initialize the map
        val apiKey = creationParams?.get("apiKey") as? String ?: ""
        
        // Basic layout params ensuring it fills the container
        mapView.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, 
            FrameLayout.LayoutParams.MATCH_PARENT
        )

        // Extract settings
        val zoomGesturesEnabled = creationParams?.get("zoomGesturesEnabled") as? Boolean ?: true
        val scrollGesturesEnabled = creationParams?.get("scrollGesturesEnabled") as? Boolean ?: true
        val tiltGesturesEnabled = creationParams?.get("tiltGesturesEnabled") as? Boolean ?: true
        val rotateGesturesEnabled = creationParams?.get("rotateGesturesEnabled") as? Boolean ?: true
        val doubleTapGesturesEnabled = creationParams?.get("doubleTapGesturesEnabled") as? Boolean ?: true
        
        val showZoomControls = creationParams?.get("showZoomControls") as? Boolean ?: true
        val showCompass = creationParams?.get("showCompass") as? Boolean ?: true
        val showMyLocationButton = creationParams?.get("showMyLocationButton") as? Boolean ?: true
        val myLocationEnabled = creationParams?.get("myLocationEnabled") as? Boolean ?: true

        val mapControlSettings = MapControlSettings.Builder()
            .setRotateGesturesEnabled(rotateGesturesEnabled)
            .setScrollGesturesEnabled(scrollGesturesEnabled)
            .setZoomGesturesEnabled(zoomGesturesEnabled)
            .setCompassEnabled(showCompass)
            .setTiltGesturesEnabled(tiltGesturesEnabled)
            .setDoubleTapGesturesEnabled(doubleTapGesturesEnabled)
            .build()

        mapView.getMap(
            apiKey = apiKey,
            olaMapCallback = object : OlaMapCallback {
                override fun onMapReady(olaMap: OlaMap) {
                    this@OlaMapPlatformView.olaMap = olaMap
                    
                    if (myLocationEnabled) {
                         try {
                             olaMap.showCurrentLocation()
                         } catch (e: Exception) {
                             println("OlaMap Error enabling MyLocation: ${e.message}")
                         }
                    }
                }

                override fun onMapError(error: String) {
                    println("OlaMap Error: $error")
                }
            },
            mapControlSettings = mapControlSettings
        )
    }

    fun addMarker(
        markerId: String,
        latitude: Double,
        longitude: Double,
        isClickable: Boolean,
        iconRotation: Float,
        isAnimationEnabled: Boolean,
        snippet: String?,
        subSnippet: String?,
        isInfoWindowDismissOnClick: Boolean
    ): String? {
        return try {
            val builder = OlaMarkerOptions.Builder()
                .setMarkerId(markerId)
                .setPosition(OlaLatLng(latitude, longitude))
                .setIsIconClickable(isClickable)
                .setIconRotation(iconRotation)
                .setIsAnimationEnable(isAnimationEnabled)
                .setIsInfoWindowDismissOnClick(isInfoWindowDismissOnClick)
            
            snippet?.let { builder.setSnippet(it) }
            subSnippet?.let { builder.setSubSnippet(it) }

            olaMap?.addMarker(builder.build())?.let { marker ->
                markers[markerId] = marker
                markerId
            }
        } catch (e: Exception) {
            println("OlaMap Error adding marker: ${e.message}")
            null
        }
    }

    fun removeMarker(markerId: String) {
        try {
            markers[markerId]?.removeMarker()
            markers.remove(markerId)
        } catch (e: Exception) {
            println("OlaMap Error removing marker: ${e.message}")
        }
    }

    fun updateMarker(
        markerId: String,
        latitude: Double?,
        longitude: Double?,
        iconRotation: Float?
    ) {
        try {
            markers[markerId]?.updateMarker(
                position = if (latitude != null && longitude != null) OlaLatLng(latitude, longitude) else null,
                iconRotation = iconRotation
            )
        } catch (e: Exception) {
            println("OlaMap Error updating marker: ${e.message}")
        }
    }

    fun hideInfoWindow(markerId: String) {
        try {
            markers[markerId]?.hideInfoWindow()
        } catch (e: Exception) {
            println("OlaMap Error hiding info window: ${e.message}")
        }
    }

    fun updateInfoWindow(markerId: String, text: String) {
        try {
            markers[markerId]?.updateInfoWindow(text)
        } catch (e: Exception) {
            println("OlaMap Error updating info window: ${e.message}")
        }
    }

    fun addPolyline(
        polylineId: String,
        points: List<Map<String, Double>>,
        color: String?,
        lineType: String?,
        width: Float?
    ): String? {
        return try {
            val olaPoints = points.map { 
                OlaLatLng(it["latitude"] ?: 0.0, it["longitude"] ?: 0.0) 
            }
            
            val builder = OlaPolylineOptions.Builder()
                .setPolylineId(polylineId)
                .setPoints(ArrayList(olaPoints))
            
            color?.let { builder.setColor(it) }
            lineType?.let { builder.setLineType(it) }
            width?.let { builder.setWidth(it) }

            olaMap?.addPolyline(builder.build())?.let { polyline ->
                polylines[polylineId] = polyline
                polylineId
            }
        } catch (e: Exception) {
            println("OlaMap Error adding polyline: ${e.message}")
            null
        }
    }

    fun removePolyline(polylineId: String) {
        try {
            polylines[polylineId]?.removePolyline()
            polylines.remove(polylineId)
        } catch (e: Exception) {
            println("OlaMap Error removing polyline: ${e.message}")
        }
    }

    fun updatePolyline(
        polylineId: String,
        points: List<Map<String, Double>>?,
        color: String?,
        width: Float?
    ) {
        try {
            val polyline = polylines[polylineId]
            points?.let {
                val olaPoints = it.map { point ->
                    OlaLatLng(point["latitude"] ?: 0.0, point["longitude"] ?: 0.0)
                }
                polyline?.setPoints(ArrayList(olaPoints))
            }
            color?.let { polyline?.setColor(it) }
            width?.let { polyline?.setWidth(it) }
        } catch (e: Exception) {
            println("OlaMap Error updating polyline: ${e.message}")
        }
    }

    fun addCircle(
        circleId: String,
        latitude: Double,
        longitude: Double,
        radius: Float,
        color: String?,
        blur: Float?,
        opacity: Float?
    ): String? {
        return try {
            val builder = OlaCircleOptions.Builder()
                .setOlaLatLng(OlaLatLng(latitude, longitude))
                .setRadius(radius)
            
            color?.let { builder.setColorHexCode(it) }
            blur?.let { builder.setCircleBlur(it) }
            opacity?.let { builder.setCircleOpacity(it) }

            olaMap?.addCircle(builder.build())?.let { circle ->
                circles[circleId] = circle
                circleId
            }
        } catch (e: Exception) {
            println("OlaMap Error adding circle: ${e.message}")
            null
        }
    }

    fun removeCircle(circleId: String) {
        try {
            circles[circleId]?.removeCircle()
            circles.remove(circleId)
        } catch (e: Exception) {
            println("OlaMap Error removing circle: ${e.message}")
        }
    }

    fun updateCircle(
        circleId: String,
        radius: Float?,
        color: String?,
        opacity: Float?
    ) {
        try {
            val circle = circles[circleId]
            radius?.let { circle?.setRadius(it) }
            color?.let { circle?.setColor(it) }
            opacity?.let { circle?.setOpacity(it) }
        } catch (e: Exception) {
            println("OlaMap Error updating circle: ${e.message}")
        }
    }

    fun addPolygon(
        polygonId: String,
        points: List<Map<String, Double>>,
        color: String?
    ): String? {
        return try {
            val olaPoints = points.map { 
                OlaLatLng(it["latitude"] ?: 0.0, it["longitude"] ?: 0.0) 
            }
            
            val builder = OlaPolygonOptions.Builder()
                .setPolygonId(polygonId)
                .setPoints(ArrayList(olaPoints))
            
            color?.let { builder.setColor(it) }

            olaMap?.addPolygon(builder.build())?.let { polygon ->
                polygons[polygonId] = polygon
                polygonId
            }
        } catch (e: Exception) {
            println("OlaMap Error adding polygon: ${e.message}")
            null
        }
    }

    fun removePolygon(polygonId: String) {
        try {
            polygons[polygonId]?.removePolygon()
            polygons.remove(polygonId)
        } catch (e: Exception) {
            println("OlaMap Error removing polygon: ${e.message}")
        }
    }

    fun updatePolygon(
        polygonId: String,
        points: List<Map<String, Double>>?,
        color: String?
    ) {
        try {
            val polygon = polygons[polygonId]
            points?.let {
                val olaPoints = it.map { point ->
                    OlaLatLng(point["latitude"] ?: 0.0, point["longitude"] ?: 0.0)
                }
                polygon?.setPoints(ArrayList(olaPoints))
            }
            color?.let { polygon?.setColor(it) }
        } catch (e: Exception) {
            println("OlaMap Error updating polygon: ${e.message}")
        }
    }

    fun addBezierCurve(
        curveId: String,
        startLatitude: Double,
        startLongitude: Double,
        endLatitude: Double,
        endLongitude: Double,
        color: String?,
        lineType: String?,
        width: Float?
    ): String? {
        return try {
            val builder = BezierCurveOptions.Builder()
                .setCurveId(curveId)
                .setStartPoint(OlaLatLng(startLatitude, startLongitude))
                .setEndPoint(OlaLatLng(endLatitude, endLongitude))
            
            color?.let { builder.setColor(it) }
            lineType?.let { builder.setLineType(it) }
            width?.let { builder.setWidth(it) }

            olaMap?.addBezierCurve(builder.build())?.let { curve ->
                bezierCurves[curveId] = curve
                curveId
            }
        } catch (e: Exception) {
            println("OlaMap Error adding bezier curve: ${e.message}")
            null
        }
    }

    fun removeBezierCurve(curveId: String) {
        try {
            bezierCurves[curveId]?.removeBezierCurve()
            bezierCurves.remove(curveId)
        } catch (e: Exception) {
            println("OlaMap Error removing bezier curve: ${e.message}")
        }
    }

    fun updateBezierCurve(
        curveId: String,
        startLatitude: Double?,
        startLongitude: Double?,
        endLatitude: Double?,
        endLongitude: Double?,
        color: String?,
        lineType: String?,
        width: Float?
    ) {
        try {
            val curve = bezierCurves[curveId]
            if (startLatitude != null && startLongitude != null && 
                endLatitude != null && endLongitude != null) {
                curve?.setPoints(
                    OlaLatLng(startLatitude, startLongitude),
                    OlaLatLng(endLatitude, endLongitude)
                )
            }
            color?.let { curve?.setColor(it) }
            lineType?.let { curve?.setLineType(it) }
            width?.let { curve?.setWidth(it) }
        } catch (e: Exception) {
            println("OlaMap Error updating bezier curve: ${e.message}")
        }
    }

    fun zoomToLocation(latitude: Double, longitude: Double, zoomLevel: Double) {
        try {
            olaMap?.zoomToLocation(OlaLatLng(latitude, longitude), zoomLevel)
        } catch (e: Exception) {
            println("OlaMap Error zooming to location: ${e.message}")
        }
    }

    fun getCurrentLocation(): Map<String, Double>? {
        return try {
            val location = olaMap?.getCurrentLocation()
            location?.let {
                mapOf(
                    "latitude" to it.latitude,
                    "longitude" to it.longitude
                )
            }
        } catch (e: Exception) {
            println("OlaMap Error getting current location: ${e.message}")
            null
        }
    }

    fun showCurrentLocation() {
        try {
            olaMap?.showCurrentLocation()
        } catch (e: Exception) {
            println("OlaMap Error showing current location: ${e.message}")
        }
    }

    fun hideCurrentLocation() {
        try {
            olaMap?.hideCurrentLocation()
        } catch (e: Exception) {
            println("OlaMap Error hiding current location: ${e.message}")
        }
    }

    fun addClusteredMarkers(
        geoJson: String,
        clusterRadius: Int?,
        defaultMarkerColor: String?,
        defaultClusterColor: String?,
        textSize: Float?,
        textColor: String?
    ): String? {
        return try {
            val clusterId = "cluster_${System.currentTimeMillis()}"
            // Note: This is a simplified implementation. 
            // Full clustering requires OlaMarkerClusterOptions and may need additional imports
            // For now, we'll store the reference for future implementation
            clusteredMarkers[clusterId] = geoJson
            clusterId
        } catch (e: Exception) {
            println("OlaMap Error adding clustered markers: ${e.message}")
            null
        }
    }

    fun updateClusteredMarkers(
        clusterId: String,
        geoJson: String,
        clusterRadius: Int?,
        defaultMarkerColor: String?,
        defaultClusterColor: String?,
        textSize: Float?,
        textColor: String?
    ) {
        try {
            // Update the clustered markers
            clusteredMarkers[clusterId] = geoJson
        } catch (e: Exception) {
            println("OlaMap Error updating clustered markers: ${e.message}")
        }
    }

    fun removeClusteredMarkers(clusterId: String) {
        try {
            clusteredMarkers.remove(clusterId)
        } catch (e: Exception) {
            println("OlaMap Error removing clustered markers: ${e.message}")
        }
    }

    override fun getView(): View {
        return mapView
    }

    override fun dispose() {
        mapInstances.remove(id)
        markers.clear()
        polylines.clear()
        circles.clear()
        polygons.clear()
        bezierCurves.clear()
        clusteredMarkers.clear()
    }
}
