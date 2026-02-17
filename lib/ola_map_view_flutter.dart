// You have generated a new plugin project without specifying the `--platforms`
// flag. A plugin project with no platform support was generated. To add a
// platform, run `flutter create -t plugin --platforms <platforms> .` under the
// same directory. You can also find a detailed instruction on how to add
// platforms in the `pubspec.yaml` at
// https://flutter.dev/to/pubspec-plugin-platforms.

import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';
import 'package:flutter/widgets.dart';

// Coordinate class
class OlaLatLng {
  final double latitude;
  final double longitude;

  const OlaLatLng(this.latitude, this.longitude);

  Map<String, dynamic> toJson() => {
    'latitude': latitude,
    'longitude': longitude,
  };
}

// Marker controller for marker operations
class OlaMapController {
  final MethodChannel _channel;

  OlaMapController._(this._channel);

  static OlaMapController? _instance;

  static OlaMapController _getController(int id) {
    _instance ??= OlaMapController._(
      MethodChannel('ola_map_view_flutter_$id'),
    );
    return _instance!;
  }

  /// Add a marker to the map
  Future<String?> addMarker({
    required OlaLatLng position,
    String? markerId,
    bool isClickable = true,
    double iconRotation = 0.0,
    bool isAnimationEnabled = true,
    String? snippet,
    String? subSnippet,
    bool isInfoWindowDismissOnClick = true,
  }) async {
    try {
      final result = await _channel.invokeMethod('addMarker', {
        'markerId': markerId ?? DateTime.now().millisecondsSinceEpoch.toString(),
        'latitude': position.latitude,
        'longitude': position.longitude,
        'isClickable': isClickable,
        'iconRotation': iconRotation,
        'isAnimationEnabled': isAnimationEnabled,
        'snippet': snippet,
        'subSnippet': subSnippet,
        'isInfoWindowDismissOnClick': isInfoWindowDismissOnClick,
      });
      return result as String?;
    } catch (e) {
      debugPrint('Error adding marker: $e');
      return null;
    }
  }

  /// Remove a marker from the map
  Future<void> removeMarker(String markerId) async {
    try {
      await _channel.invokeMethod('removeMarker', {'markerId': markerId});
    } catch (e) {
      debugPrint('Error removing marker: $e');
    }
  }

  /// Update an existing marker
  Future<void> updateMarker({
    required String markerId,
    OlaLatLng? position,
    double? iconRotation,
  }) async {
    try {
      final args = <String, dynamic>{'markerId': markerId};
      if (position != null) {
        args['latitude'] = position.latitude;
        args['longitude'] = position.longitude;
      }
      if (iconRotation != null) {
        args['iconRotation'] = iconRotation;
      }
      await _channel.invokeMethod('updateMarker', args);
    } catch (e) {
      debugPrint('Error updating marker: $e');
    }
  }

  /// Hide the info window for a marker
  Future<void> hideInfoWindow(String markerId) async {
    try {
      await _channel.invokeMethod('hideInfoWindow', {'markerId': markerId});
    } catch (e) {
      debugPrint('Error hiding info window: $e');
    }
  }

  /// Update the info window text for a marker
  Future<void> updateInfoWindow(String markerId, String text) async {
    try {
      await _channel.invokeMethod('updateInfoWindow', {
        'markerId': markerId,
        'text': text,
      });
    } catch (e) {
      debugPrint('Error updating info window: $e');
    }
  }

  /// Add a polyline to the map
  Future<String?> addPolyline({
    required List<OlaLatLng> points,
    String? polylineId,
    String? color,
    String? lineType,
    double? width,
  }) async {
    try {
      final result = await _channel.invokeMethod('addPolyline', {
        'polylineId': polylineId ?? DateTime.now().millisecondsSinceEpoch.toString(),
        'points': points.map((p) => {'latitude': p.latitude, 'longitude': p.longitude}).toList(),
        'color': color,
        'lineType': lineType,
        'width': width,
      });
      return result as String?;
    } catch (e) {
      debugPrint('Error adding polyline: $e');
      return null;
    }
  }

  /// Remove a polyline from the map
  Future<void> removePolyline(String polylineId) async {
    try {
      await _channel.invokeMethod('removePolyline', {'polylineId': polylineId});
    } catch (e) {
      debugPrint('Error removing polyline: $e');
    }
  }

  /// Update polyline points
  Future<void> updatePolyline({
    required String polylineId,
    List<OlaLatLng>? points,
    String? color,
    double? width,
  }) async {
    try {
      final args = <String, dynamic>{'polylineId': polylineId};
      if (points != null) {
        args['points'] = points.map((p) => {'latitude': p.latitude, 'longitude': p.longitude}).toList();
      }
      if (color != null) {
        args['color'] = color;
      }
      if (width != null) {
        args['width'] = width;
      }
      await _channel.invokeMethod('updatePolyline', args);
    } catch (e) {
      debugPrint('Error updating polyline: $e');
    }
  }

  /// Add a circle to the map
  Future<String?> addCircle({
    required OlaLatLng center,
    required double radius,
    String? circleId,
    String? color,
    double? blur,
    double? opacity,
  }) async {
    try {
      final result = await _channel.invokeMethod('addCircle', {
        'circleId': circleId ?? DateTime.now().millisecondsSinceEpoch.toString(),
        'latitude': center.latitude,
        'longitude': center.longitude,
        'radius': radius,
        'color': color,
        'blur': blur,
        'opacity': opacity,
      });
      return result as String?;
    } catch (e) {
      debugPrint('Error adding circle: $e');
      return null;
    }
  }

  /// Remove a circle from the map
  Future<void> removeCircle(String circleId) async {
    try {
      await _channel.invokeMethod('removeCircle', {'circleId': circleId});
    } catch (e) {
      debugPrint('Error removing circle: $e');
    }
  }

  /// Update circle properties
  Future<void> updateCircle({
    required String circleId,
    double? radius,
    String? color,
    double? opacity,
  }) async {
    try {
      final args = <String, dynamic>{'circleId': circleId};
      if (radius != null) {
        args['radius'] = radius;
      }
      if (color != null) {
        args['color'] = color;
      }
      if (opacity != null) {
        args['opacity'] = opacity;
      }
      await _channel.invokeMethod('updateCircle', args);
    } catch (e) {
      debugPrint('Error updating circle: $e');
    }
  }

  /// Add a polygon to the map
  Future<String?> addPolygon({
    required List<OlaLatLng> points,
    String? polygonId,
    String? color,
  }) async {
    try {
      final result = await _channel.invokeMethod('addPolygon', {
        'polygonId': polygonId ?? DateTime.now().millisecondsSinceEpoch.toString(),
        'points': points.map((p) => {'latitude': p.latitude, 'longitude': p.longitude}).toList(),
        'color': color,
      });
      return result as String?;
    } catch (e) {
      debugPrint('Error adding polygon: $e');
      return null;
    }
  }

  /// Remove a polygon from the map
  Future<void> removePolygon(String polygonId) async {
    try {
      await _channel.invokeMethod('removePolygon', {'polygonId': polygonId});
    } catch (e) {
      debugPrint('Error removing polygon: $e');
    }
  }

  /// Update polygon properties
  Future<void> updatePolygon({
    required String polygonId,
    List<OlaLatLng>? points,
    String? color,
  }) async {
    try {
      final args = <String, dynamic>{'polygonId': polygonId};
      if (points != null) {
        args['points'] = points.map((p) => {'latitude': p.latitude, 'longitude': p.longitude}).toList();
      }
      if (color != null) {
        args['color'] = color;
      }
      await _channel.invokeMethod('updatePolygon', args);
    } catch (e) {
      debugPrint('Error updating polygon: $e');
    }
  }

  /// Add a bezier curve to the map
  Future<String?> addBezierCurve({
    required OlaLatLng startPoint,
    required OlaLatLng endPoint,
    String? curveId,
    String? color,
    String? lineType,
    double? width,
  }) async {
    try {
      final result = await _channel.invokeMethod('addBezierCurve', {
        'curveId': curveId ?? DateTime.now().millisecondsSinceEpoch.toString(),
        'startLatitude': startPoint.latitude,
        'startLongitude': startPoint.longitude,
        'endLatitude': endPoint.latitude,
        'endLongitude': endPoint.longitude,
        'color': color,
        'lineType': lineType,
        'width': width,
      });
      return result as String?;
    } catch (e) {
      debugPrint('Error adding bezier curve: $e');
      return null;
    }
  }

  /// Remove a bezier curve from the map
  Future<void> removeBezierCurve(String curveId) async {
    try {
      await _channel.invokeMethod('removeBezierCurve', {'curveId': curveId});
    } catch (e) {
      debugPrint('Error removing bezier curve: $e');
    }
  }

  /// Update bezier curve properties
  Future<void> updateBezierCurve({
    required String curveId,
    OlaLatLng? startPoint,
    OlaLatLng? endPoint,
    String? color,
    String? lineType,
    double? width,
  }) async {
    try {
      final args = <String, dynamic>{'curveId': curveId};
      if (startPoint != null) {
        args['startLatitude'] = startPoint.latitude;
        args['startLongitude'] = startPoint.longitude;
      }
      if (endPoint != null) {
        args['endLatitude'] = endPoint.latitude;
        args['endLongitude'] = endPoint.longitude;
      }
      if (color != null) {
        args['color'] = color;
      }
      if (lineType != null) {
        args['lineType'] = lineType;
      }
      if (width != null) {
        args['width'] = width;
      }
      await _channel.invokeMethod('updateBezierCurve', args);
    } catch (e) {
      debugPrint('Error updating bezier curve: $e');
    }
  }

  /// Zoom to a specific location on the map
  Future<void> zoomToLocation(OlaLatLng location, double zoomLevel) async {
    try {
      await _channel.invokeMethod('zoomToLocation', {
        'latitude': location.latitude,
        'longitude': location.longitude,
        'zoomLevel': zoomLevel,
      });
    } catch (e) {
      debugPrint('Error zooming to location: $e');
    }
  }

  /// Zoom in on the map
  Future<void> zoomIn() async {
    try {
      await _channel.invokeMethod('zoomIn');
    } catch (e) {
      debugPrint('Error zooming in: $e');
    }
  }

  /// Zoom out on the map
  Future<void> zoomOut() async {
    try {
      await _channel.invokeMethod('zoomOut');
    } catch (e) {
      debugPrint('Error zooming out: $e');
    }
  }

  /// Get the user's current location
  Future<OlaLatLng?> getCurrentLocation() async {
    try {
      final result = await _channel.invokeMethod('getCurrentLocation');
      if (result != null && result is Map) {
        final latitude = result['latitude'] as double?;
        final longitude = result['longitude'] as double?;
        if (latitude != null && longitude != null) {
          return OlaLatLng(latitude, longitude);
        }
      }
      return null;
    } catch (e) {
      debugPrint('Error getting current location: $e');
      return null;
    }
  }

  /// Show the user's current location on the map
  Future<void> showCurrentLocation() async {
    try {
      await _channel.invokeMethod('showCurrentLocation');
    } catch (e) {
      debugPrint('Error showing current location: $e');
    }
  }

  /// Hide the user's current location from the map
  Future<void> hideCurrentLocation() async {
    try {
      await _channel.invokeMethod('hideCurrentLocation');
    } catch (e) {
      debugPrint('Error hiding current location: $e');
    }
  }

  /// Add clustered markers using GeoJSON string
  Future<String?> addClusteredMarkers({
    required String geoJson,
    int? clusterRadius,
    String? defaultMarkerColor,
    String? defaultClusterColor,
    double? textSize,
    String? textColor,
  }) async {
    try {
      final result = await _channel.invokeMethod('addClusteredMarkers', {
        'geoJson': geoJson,
        'clusterRadius': clusterRadius,
        'defaultMarkerColor': defaultMarkerColor,
        'defaultClusterColor': defaultClusterColor,
        'textSize': textSize,
        'textColor': textColor,
      });
      return result as String?;
    } catch (e) {
      debugPrint('Error adding clustered markers: $e');
      return null;
    }
  }

  /// Update clustered markers with new GeoJSON and options
  Future<void> updateClusteredMarkers({
    required String clusterId,
    required String geoJson,
    int? clusterRadius,
    String? defaultMarkerColor,
    String? defaultClusterColor,
    double? textSize,
    String? textColor,
  }) async {
    try {
      await _channel.invokeMethod('updateClusteredMarkers', {
        'clusterId': clusterId,
        'geoJson': geoJson,
        'clusterRadius': clusterRadius,
        'defaultMarkerColor': defaultMarkerColor,
        'defaultClusterColor': defaultClusterColor,
        'textSize': textSize,
        'textColor': textColor,
      });
    } catch (e) {
      debugPrint('Error updating clustered markers: $e');
    }
  }

  /// Remove clustered markers from the map
  Future<void> removeClusteredMarkers(String clusterId) async {
    try {
      await _channel.invokeMethod('removeClusteredMarkers', {'clusterId': clusterId});
    } catch (e) {
      debugPrint('Error removing clustered markers: $e');
    }
  }
}

class OlaMapView extends StatelessWidget {
  final String apiKey;
  final void Function(int id)? onMapCreated;
  final void Function(OlaMapController controller)? onControllerReady;
  final bool showZoomControls;
  final bool showCompass;
  final bool showMyLocationButton;
  final bool myLocationEnabled;
  final bool zoomGesturesEnabled;
  final bool scrollGesturesEnabled;
  final bool tiltGesturesEnabled;
  final bool rotateGesturesEnabled;
  final bool doubleTapGesturesEnabled;

  const OlaMapView({
    super.key,
    required this.apiKey,
    this.onMapCreated,
    this.onControllerReady,
    this.showZoomControls = true,
    this.showCompass = true,
    this.showMyLocationButton = true,
    this.myLocationEnabled = true,
    this.zoomGesturesEnabled = true,
    this.scrollGesturesEnabled = true,
    this.tiltGesturesEnabled = true,
    this.rotateGesturesEnabled = true,
    this.doubleTapGesturesEnabled = true,
  });

  @override
  Widget build(BuildContext context) {
    const String viewType = 'ola_map_view_flutter';
    final Map<String, dynamic> creationParams = <String, dynamic>{
      'apiKey': apiKey,
      'showZoomControls': showZoomControls,
      'showCompass': showCompass,
      'showMyLocationButton': showMyLocationButton,
      'myLocationEnabled': myLocationEnabled,
      'zoomGesturesEnabled': zoomGesturesEnabled,
      'scrollGesturesEnabled': scrollGesturesEnabled,
      'tiltGesturesEnabled': tiltGesturesEnabled,
      'rotateGesturesEnabled': rotateGesturesEnabled,
      'doubleTapGesturesEnabled': doubleTapGesturesEnabled,
    };

    if (defaultTargetPlatform == TargetPlatform.android) {
        return AndroidView(
          viewType: viewType,
          layoutDirection: TextDirection.ltr,
          creationParams: creationParams,
          creationParamsCodec: const StandardMessageCodec(),
          onPlatformViewCreated: (id) {
            onMapCreated?.call(id);
            onControllerReady?.call(OlaMapController._getController(id));
          },
        );
    }
    
    return Text('$defaultTargetPlatform is not yet supported by the ola_map_view_flutter plugin');
  }
}
