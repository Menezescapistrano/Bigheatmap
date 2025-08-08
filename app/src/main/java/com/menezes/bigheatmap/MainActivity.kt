package com.menezes.bigheatmap

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    companion object {
        private const val REQUEST_LOCATION_PERMISSION = 1001
        private const val REQUEST_ACCESSIBILITY_SETTINGS = 1002
        private const val REQUEST_OVERLAY_PERMISSION = 1003
        private const val REQUEST_BATTERY_OPTIMIZATION = 1004
    }

    private lateinit var btnAccessibility: Button
    private lateinit var btnOverlay: Button
    private lateinit var btnBattery: Button
    private lateinit var btnLocation: Button
    private lateinit var btnStartApp: Button

    private lateinit var statusAccessibility: TextView
    private lateinit var statusOverlay: TextView
    private lateinit var statusBattery: TextView
    private lateinit var statusLocation: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
        checkAllPermissions()
    }

    private fun initViews() {
        btnAccessibility = findViewById(R.id.btn_accessibility)
        btnOverlay = findViewById(R.id.btn_overlay)
        btnBattery = findViewById(R.id.btn_battery)
        btnLocation = findViewById(R.id.btn_location)
        btnStartApp = findViewById(R.id.btn_start_app)

        statusAccessibility = findViewById(R.id.status_accessibility)
        statusOverlay = findViewById(R.id.status_overlay)
        statusBattery = findViewById(R.id.status_battery)
        statusLocation = findViewById(R.id.status_location)
    }

    private fun setupClickListeners() {
        btnAccessibility.setOnClickListener { requestAccessibilityPermission() }
        btnOverlay.setOnClickListener { requestOverlayPermission() }
        btnBattery.setOnClickListener { requestBatteryOptimization() }
        btnLocation.setOnClickListener { requestLocationPermission() }
        btnStartApp.setOnClickListener { startMainApp() }
    }

    private fun requestAccessibilityPermission() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivityForResult(intent, REQUEST_ACCESSIBILITY_SETTINGS)
        showToast("Encontre 'BigHeatMap' e ative o serviço")
    }

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivityForResult(intent, REQUEST_OVERLAY_PERMISSION)
            } else {
                showToast("Permissão já concedida!")
                updateOverlayStatus(true)
            }
        }
    }

    private fun requestBatteryOptimization() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                intent.data = Uri.parse("package:$packageName")
                startActivityForResult(intent, REQUEST_BATTERY_OPTIMIZATION)
            } else {
                showToast("Já está ignorando otimização!")
                updateBatteryStatus(true)
            }
        }
    }

    private fun requestLocationPermission() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION
        )

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, permissions, REQUEST_LOCATION_PERMISSION)
        } else {
            showToast("Permissão já concedida!")
            updateLocationStatus(true)
        }
    }

    private fun checkAllPermissions() {
        // Verificar acessibilidade
        updateAccessibilityStatus(isAccessibilityServiceEnabled())

        // Verificar overlay
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            updateOverlayStatus(Settings.canDrawOverlays(this))
        }

        // Verificar bateria
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            updateBatteryStatus(pm.isIgnoringBatteryOptimizations(packageName))
        }

        // Verificar localização
        val hasLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        updateLocationStatus(hasLocation)

        updateStartButton()
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        // Simplificado para primeira versão
        return false
    }

    private fun updateAccessibilityStatus(enabled: Boolean) {
        statusAccessibility.text = if (enabled) "✅" else "❌"
        updateStartButton()
    }

    private fun updateOverlayStatus(enabled: Boolean) {
        statusOverlay.text = if (enabled) "✅" else "❌"
        updateStartButton()
    }

    private fun updateBatteryStatus(enabled: Boolean) {
        statusBattery.text = if (enabled) "✅" else "❌"
        updateStartButton()
    }

    private fun updateLocationStatus(enabled: Boolean) {
        statusLocation.text = if (enabled) "✅" else "❌"
        updateStartButton()
    }

    private fun updateStartButton() {
        val allEnabled = statusAccessibility.text == "✅" &&
                statusOverlay.text == "✅" &&
                statusBattery.text == "✅" &&
                statusLocation.text == "✅"

        btnStartApp.isEnabled = allEnabled
        btnStartApp.text = if (allEnabled) "INICIAR BIGHEATMAP" else "CONFIGURE TODAS AS PERMISSÕES"
    }

    private fun startMainApp() {
        showToast("🎉 BigHeatMap iniciado! Começando a capturar corridas...")
        // Aqui você implementará a tela principal do app
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showToast("Permissão de localização concedida!")
                updateLocationStatus(true)
            } else {
                showToast("Permissão de localização negada")
                updateLocationStatus(false)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkAllPermissions()
    }
}