package com.example.myapplication.ui.components

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapplication.data.Court
import com.example.myapplication.data.DeviceLocation

/**
 * 100% Free OpenStreetMap component using Leaflet and modern CartoDB Positron tiles.
 * - Zero API key required ($0 cost)
 * - Zero Google Cloud billing required
 * - Interactive pins for every sports venue
 * - Supports user GPS location marker
 * - Interactive popup with "Book This Court" callback to Compose
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FreeCourtMap(
    courts: List<Court>,
    currentLocation: DeviceLocation?,
    onSelectCourt: (Court) -> Unit,
    modifier: Modifier = Modifier
) {
    val centerLat = currentLocation?.latitude ?: courts.firstOrNull()?.latitude ?: 37.7749
    val centerLng = currentLocation?.longitude ?: courts.firstOrNull()?.longitude ?: -122.4194

    val courtsMap = remember(courts) { courts.associateBy { it.id } }

    val htmlContent = remember(courts, currentLocation) {
        val markersJs = StringBuilder()
        courts.forEach { court ->
            val emoji = getSportEmoji(court.sportType)
            val escapedName = court.name.replace("'", "\\'")
            val escapedLoc = court.location.replace("'", "\\'")
            markersJs.append(
                """
                var marker_${court.id} = L.marker([${court.latitude}, ${court.longitude}], {
                    icon: L.divIcon({
                        className: 'custom-court-pin',
                        html: '<div style="background:#15803D;color:white;padding:4px 8px;border-radius:12px;font-weight:700;font-size:12px;box-shadow:0 3px 8px rgba(0,0,0,0.3);white-space:nowrap;display:flex;align-items:center;gap:4px;border:2px solid white;">$emoji ${court.pricePerHour}</div>',
                        iconSize: [60, 30],
                        iconAnchor: [30, 15]
                    })
                }).addTo(map);

                marker_${court.id}.bindPopup(`
                    <div style="font-family:system-ui,sans-serif;padding:6px;min-width:180px;">
                        <div style="font-size:11px;font-weight:700;color:#15803D;text-transform:uppercase;">$emoji ${court.sportType}</div>
                        <div style="font-size:14px;font-weight:700;color:#0F172A;margin-top:2px;">$escapedName</div>
                        <div style="font-size:11px;color:#64748B;margin-top:2px;">$escapedLoc</div>
                        <div style="font-size:12px;font-weight:600;color:#0F172A;margin-top:6px;">⭐ ${court.rating} · ${court.pricePerHour}</div>
                        <button onclick="AndroidBridge.selectCourt('${court.id}')" style="margin-top:8px;width:100%;background:#15803D;color:white;border:none;padding:8px 12px;border-radius:8px;font-weight:700;font-size:12px;cursor:pointer;">Book This Court →</button>
                    </div>
                `);
                """.trimIndent()
            )
        }

        val userLocationMarker = if (currentLocation != null) {
            """
            L.marker([${currentLocation.latitude}, ${currentLocation.longitude}], {
                icon: L.divIcon({
                    className: 'user-pin',
                    html: '<div style="width:16px;height:16px;background:#2563EB;border-radius:50%;border:3px solid white;box-shadow:0 0 10px rgba(37,99,235,0.6);"></div>',
                    iconSize: [20, 20],
                    iconAnchor: [10, 10]
                })
            }).addTo(map).bindPopup("<b>You are here</b>");
            """.trimIndent()
        } else ""

        """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
            <style>
                body { margin: 0; padding: 0; background: #F8FAFC; }
                #map { width: 100vw; height: 100vh; }
                .leaflet-popup-content-wrapper { border-radius: 14px; box-shadow: 0 10px 25px rgba(0,0,0,0.15); }
                .leaflet-popup-content { margin: 10px 12px; line-height: 1.4; }
                .leaflet-control-zoom { border-radius: 8px !important; overflow: hidden; border: none !important; box-shadow: 0 4px 12px rgba(0,0,0,0.12) !important; }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script>
                var map = L.map('map', { zoomControl: true }).setView([$centerLat, $centerLng], 13);
                
                // Clean CartoDB Positron Light Tiles (free, high contrast, clean)
                L.tileLayer('https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png', {
                    maxZoom: 19,
                    attribution: '&copy; OpenStreetMap &copy; CARTO'
                }).addTo(map);

                $markersJs
                $userLocationMarker
            </script>
        </body>
        </html>
        """.trimIndent()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF8FAFC))
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    addJavascriptInterface(object {
                        @JavascriptInterface
                        fun selectCourt(courtId: String) {
                            post {
                                courtsMap[courtId]?.let { onSelectCourt(it) }
                            }
                        }
                    }, "AndroidBridge")
                    loadDataWithBaseURL("https://openstreetmap.org", htmlContent, "text/html", "UTF-8", null)
                }
            },
            update = { webView ->
                webView.loadDataWithBaseURL("https://openstreetmap.org", htmlContent, "text/html", "UTF-8", null)
            }
        )
    }
}
