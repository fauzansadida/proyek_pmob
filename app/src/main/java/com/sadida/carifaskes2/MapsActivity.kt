package com.sadida.carifaskes2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

class MapsActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private lateinit var dbHelper: FaskesDBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ===== OSM CONFIG =====
        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osmdroid", MODE_PRIVATE)
        )

        setContentView(R.layout.activity_maps)

        // ===== INIT MAP =====
        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        map.controller.setZoom(13.0)
        map.controller.setCenter(GeoPoint(-7.797068, 110.370529)) // Jogja

        // ===== DATABASE =====
        dbHelper = FaskesDBHelper(this)
        if (dbHelper.isDataEmpty()) {
            insertDummyData()
        }

        tampilkanSemuaFaskes()

        // ===== SEARCH =====
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val btnSearch = findViewById<Button>(R.id.btnSearch)

        btnSearch.setOnClickListener {
            val keyword = etSearch.text.toString().lowercase()
            map.overlays.clear()

            val data = if (keyword.isEmpty()) {
                dbHelper.getAllFaskes()
            } else {
                dbHelper.getFaskesByJenis(keyword)
            }

            for (f in data) {
                tambahMarker(f.lat, f.lon, f.nama, f.jenis)
            }

            tambahLongPressHandler()
            map.invalidate()
        }

        // ===== LONG PRESS HANDLER =====
        tambahLongPressHandler()
    }

    // =================================
    // TAMPILKAN SEMUA FASKES
    // =================================
    private fun tampilkanSemuaFaskes() {
        map.overlays.clear()

        val list = dbHelper.getAllFaskes()
        for (f in list) {
            tambahMarker(f.lat, f.lon, f.nama, f.jenis)
        }

        tambahLongPressHandler()
        map.invalidate()
    }

    // =================================
    // TAMBAH MARKER
    // =================================
    private fun tambahMarker(lat: Double, lon: Double, nama: String, jenis: String) {
        val marker = Marker(map)
        marker.position = GeoPoint(lat, lon)
        marker.title = nama
        marker.subDescription = jenis

        // Klik 1x → tampilkan nama
        marker.setOnMarkerClickListener { m, _ ->
            m.showInfoWindow()
            true
        }

        map.overlays.add(marker)
    }

    // =================================
    // LONG PRESS MAP (DEKAT MARKER)
    // =================================
    private fun tambahLongPressHandler() {
        val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {

            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                return false
            }

            override fun longPressHelper(p: GeoPoint): Boolean {
                for (overlay in map.overlays) {
                    if (overlay is Marker) {
                        val jarak = overlay.position.distanceToAsDouble(p)
                        if (jarak < 50) { // radius 50 meter
                            tampilkanDialogNavigasi(
                                overlay.position.latitude,
                                overlay.position.longitude,
                                overlay.title ?: "Lokasi"
                            )
                            return true
                        }
                    }
                }
                return false
            }
        })

        map.overlays.add(eventsOverlay)
    }

    // =================================
    // DIALOG NAVIGASI
    // =================================
    private fun tampilkanDialogNavigasi(lat: Double, lon: Double, nama: String) {
        AlertDialog.Builder(this)
            .setTitle(nama)
            .setMessage("Buka rute ke lokasi ini di Google Maps?")
            .setPositiveButton("Ya") { _, _ ->
                bukaGoogleMaps(lat, lon)
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    // =================================
    // BUKA GOOGLE MAPS
    // =================================
    private fun bukaGoogleMaps(lat: Double, lon: Double) {
        val uri = Uri.parse("google.navigation:q=$lat,$lon")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.setPackage("com.google.android.apps.maps")
        startActivity(intent)
    }

    // =================================
    // DATA DUMMY
    // =================================
    private fun insertDummyData() {

        // RUMAH SAKIT
        dbHelper.insertFaskes("RSUP Dr. Sardjito", "Rumah Sakit", -7.768611, 110.372778)
        dbHelper.insertFaskes("RS Bethesda", "Rumah Sakit", -7.782889, 110.378889)
        dbHelper.insertFaskes("RS Panti Rapih", "Rumah Sakit", -7.781111, 110.381944)
        dbHelper.insertFaskes("RS PKU Muhammadiyah", "Rumah Sakit", -7.801111, 110.364444)
        dbHelper.insertFaskes("RS JIH", "Rumah Sakit", -7.757222, 110.403333)

        // KLINIK
        dbHelper.insertFaskes("Klinik Pratama UGM", "Klinik", -7.770556, 110.377222)
        dbHelper.insertFaskes("Klinik Medika Sehat", "Klinik", -7.795833, 110.369444)

        // APOTEK
        dbHelper.insertFaskes("Apotek K-24 Gejayan", "Apotek", -7.771667, 110.389444)
        dbHelper.insertFaskes("Apotek Kimia Farma Malioboro", "Apotek", -7.792778, 110.365833)
    }
}
