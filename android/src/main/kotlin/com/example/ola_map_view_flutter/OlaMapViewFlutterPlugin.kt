package com.example.ola_map_view_flutter

import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result
import io.flutter.plugin.common.BinaryMessenger

/** OlaMapViewFlutterPlugin */
class OlaMapViewFlutterPlugin : FlutterPlugin {
    private lateinit var binaryMessenger: BinaryMessenger
    private val methodChannels = mutableMapOf<Int, MethodChannel>()

    override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        binaryMessenger = flutterPluginBinding.binaryMessenger
        
        flutterPluginBinding.platformViewRegistry.registerViewFactory(
            "ola_map_view_flutter", 
            OlaMapViewFactory(this)
        )
    }

    fun setupMethodChannel(id: Int) {
        val channel = MethodChannel(binaryMessenger, "ola_map_view_flutter_$id")
        channel.setMethodCallHandler { call, result ->
            handleMethodCall(id, call, result)
        }
        methodChannels[id] = channel
    }

    private fun handleMethodCall(id: Int, call: MethodCall, result: Result) {
        val mapView = OlaMapPlatformView.getInstance(id)
        
        if (mapView == null) {
            result.error("MAP_NOT_FOUND", "Map instance not found for id: $id", null)
            return
        }

        when (call.method) {
            "addMarker" -> {
                val markerId = call.argument<String>("markerId")
                val latitude = call.argument<Double>("latitude")
                val longitude = call.argument<Double>("longitude")
                val isClickable = call.argument<Boolean>("isClickable") ?: true
                val iconRotation = call.argument<Double>("iconRotation")?.toFloat() ?: 0f
                val isAnimationEnabled = call.argument<Boolean>("isAnimationEnabled") ?: true
                val snippet = call.argument<String>("snippet")
                val subSnippet = call.argument<String>("subSnippet")
                val isInfoWindowDismissOnClick = call.argument<Boolean>("isInfoWindowDismissOnClick") ?: true

                if (markerId != null && latitude != null && longitude != null) {
                    val addedMarkerId = mapView.addMarker(
                        markerId, latitude, longitude, isClickable, iconRotation, 
                        isAnimationEnabled, snippet, subSnippet, isInfoWindowDismissOnClick
                    )
                    result.success(addedMarkerId)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing required arguments", null)
                }
            }
            "removeMarker" -> {
                val markerId = call.argument<String>("markerId")
                if (markerId != null) {
                    mapView.removeMarker(markerId)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing markerId", null)
                }
            }
            "updateMarker" -> {
                val markerId = call.argument<String>("markerId")
                val latitude = call.argument<Double>("latitude")
                val longitude = call.argument<Double>("longitude")
                val iconRotation = call.argument<Double>("iconRotation")?.toFloat()

                if (markerId != null) {
                    mapView.updateMarker(markerId, latitude, longitude, iconRotation)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing markerId", null)
                }
            }
            "hideInfoWindow" -> {
                val markerId = call.argument<String>("markerId")
                if (markerId != null) {
                    mapView.hideInfoWindow(markerId)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing markerId", null)
                }
            }
            "updateInfoWindow" -> {
                val markerId = call.argument<String>("markerId")
                val text = call.argument<String>("text")
                if (markerId != null && text != null) {
                    mapView.updateInfoWindow(markerId, text)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing markerId or text", null)
                }
            }
            "addPolyline" -> {
                val polylineId = call.argument<String>("polylineId")
                val points = call.argument<List<Map<String, Double>>>("points")
                val color = call.argument<String>("color")
                val lineType = call.argument<String>("lineType")
                val width = call.argument<Double>("width")?.toFloat()

                if (polylineId != null && points != null) {
                    val addedPolylineId = mapView.addPolyline(
                        polylineId, points, color, lineType, width
                    )
                    result.success(addedPolylineId)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing required arguments", null)
                }
            }
            "removePolyline" -> {
                val polylineId = call.argument<String>("polylineId")
                if (polylineId != null) {
                    mapView.removePolyline(polylineId)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing polylineId", null)
                }
            }
            "updatePolyline" -> {
                val polylineId = call.argument<String>("polylineId")
                val points = call.argument<List<Map<String, Double>>>("points")
                val color = call.argument<String>("color")
                val width = call.argument<Double>("width")?.toFloat()

                if (polylineId != null) {
                    mapView.updatePolyline(polylineId, points, color, width)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing polylineId", null)
                }
            }
            "addCircle" -> {
                val circleId = call.argument<String>("circleId")
                val latitude = call.argument<Double>("latitude")
                val longitude = call.argument<Double>("longitude")
                val radius = call.argument<Double>("radius")?.toFloat()
                val color = call.argument<String>("color")
                val blur = call.argument<Double>("blur")?.toFloat()
                val opacity = call.argument<Double>("opacity")?.toFloat()

                if (circleId != null && latitude != null && longitude != null && radius != null) {
                    val addedCircleId = mapView.addCircle(
                        circleId, latitude, longitude, radius, color, blur, opacity
                    )
                    result.success(addedCircleId)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing required arguments", null)
                }
            }
            "removeCircle" -> {
                val circleId = call.argument<String>("circleId")
                if (circleId != null) {
                    mapView.removeCircle(circleId)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing circleId", null)
                }
            }
            "updateCircle" -> {
                val circleId = call.argument<String>("circleId")
                val radius = call.argument<Double>("radius")?.toFloat()
                val color = call.argument<String>("color")
                val opacity = call.argument<Double>("opacity")?.toFloat()

                if (circleId != null) {
                    mapView.updateCircle(circleId, radius, color, opacity)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing circleId", null)
                }
            }
            "addPolygon" -> {
                val polygonId = call.argument<String>("polygonId")
                val points = call.argument<List<Map<String, Double>>>("points")
                val color = call.argument<String>("color")

                if (polygonId != null && points != null) {
                    val addedPolygonId = mapView.addPolygon(polygonId, points, color)
                    result.success(addedPolygonId)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing required arguments", null)
                }
            }
            "removePolygon" -> {
                val polygonId = call.argument<String>("polygonId")
                if (polygonId != null) {
                    mapView.removePolygon(polygonId)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing polygonId", null)
                }
            }
            "updatePolygon" -> {
                val polygonId = call.argument<String>("polygonId")
                val points = call.argument<List<Map<String, Double>>>("points")
                val color = call.argument<String>("color")

                if (polygonId != null) {
                    mapView.updatePolygon(polygonId, points, color)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing polygonId", null)
                }
            }
            "addBezierCurve" -> {
                val curveId = call.argument<String>("curveId")
                val startLatitude = call.argument<Double>("startLatitude")
                val startLongitude = call.argument<Double>("startLongitude")
                val endLatitude = call.argument<Double>("endLatitude")
                val endLongitude = call.argument<Double>("endLongitude")
                val color = call.argument<String>("color")
                val lineType = call.argument<String>("lineType")
                val width = call.argument<Double>("width")?.toFloat()

                if (curveId != null && startLatitude != null && startLongitude != null &&
                    endLatitude != null && endLongitude != null) {
                    val addedCurveId = mapView.addBezierCurve(
                        curveId, startLatitude, startLongitude, endLatitude, endLongitude,
                        color, lineType, width
                    )
                    result.success(addedCurveId)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing required arguments", null)
                }
            }
            "removeBezierCurve" -> {
                val curveId = call.argument<String>("curveId")
                if (curveId != null) {
                    mapView.removeBezierCurve(curveId)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing curveId", null)
                }
            }
            "updateBezierCurve" -> {
                val curveId = call.argument<String>("curveId")
                val startLatitude = call.argument<Double>("startLatitude")
                val startLongitude = call.argument<Double>("startLongitude")
                val endLatitude = call.argument<Double>("endLatitude")
                val endLongitude = call.argument<Double>("endLongitude")
                val color = call.argument<String>("color")
                val lineType = call.argument<String>("lineType")
                val width = call.argument<Double>("width")?.toFloat()

                if (curveId != null) {
                    mapView.updateBezierCurve(
                        curveId, startLatitude, startLongitude, endLatitude, endLongitude,
                        color, lineType, width
                    )
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing curveId", null)
                }
            }
            "zoomToLocation" -> {
                val latitude = call.argument<Double>("latitude")
                val longitude = call.argument<Double>("longitude")
                val zoomLevel = call.argument<Double>("zoomLevel")

                if (latitude != null && longitude != null && zoomLevel != null) {
                    mapView.zoomToLocation(latitude, longitude, zoomLevel)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing required arguments", null)
                }
            }
            "getCurrentLocation" -> {
                val location = mapView.getCurrentLocation()
                result.success(location)
            }
            "showCurrentLocation" -> {
                mapView.showCurrentLocation()
                result.success(null)
            }
            "hideCurrentLocation" -> {
                mapView.hideCurrentLocation()
                result.success(null)
            }
            "addClusteredMarkers" -> {
                val geoJson = call.argument<String>("geoJson")
                val clusterRadius = call.argument<Int>("clusterRadius")
                val defaultMarkerColor = call.argument<String>("defaultMarkerColor")
                val defaultClusterColor = call.argument<String>("defaultClusterColor")
                val textSize = call.argument<Double>("textSize")?.toFloat()
                val textColor = call.argument<String>("textColor")

                if (geoJson != null) {
                    val clusterId = mapView.addClusteredMarkers(
                        geoJson, clusterRadius, defaultMarkerColor, 
                        defaultClusterColor, textSize, textColor
                    )
                    result.success(clusterId)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing geoJson", null)
                }
            }
            "updateClusteredMarkers" -> {
                val clusterId = call.argument<String>("clusterId")
                val geoJson = call.argument<String>("geoJson")
                val clusterRadius = call.argument<Int>("clusterRadius")
                val defaultMarkerColor = call.argument<String>("defaultMarkerColor")
                val defaultClusterColor = call.argument<String>("defaultClusterColor")
                val textSize = call.argument<Double>("textSize")?.toFloat()
                val textColor = call.argument<String>("textColor")

                if (clusterId != null && geoJson != null) {
                    mapView.updateClusteredMarkers(
                        clusterId, geoJson, clusterRadius, defaultMarkerColor,
                        defaultClusterColor, textSize, textColor
                    )
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing required arguments", null)
                }
            }
            "removeClusteredMarkers" -> {
                val clusterId = call.argument<String>("clusterId")
                if (clusterId != null) {
                    mapView.removeClusteredMarkers(clusterId)
                    result.success(null)
                } else {
                    result.error("INVALID_ARGUMENTS", "Missing clusterId", null)
                }
            }
            else -> result.notImplemented()
        }
    }

    fun removeMethodChannel(id: Int) {
        methodChannels.remove(id)?.setMethodCallHandler(null)
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        methodChannels.values.forEach { it.setMethodCallHandler(null) }
        methodChannels.clear()
    }
}
