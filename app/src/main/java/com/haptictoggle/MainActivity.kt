package com.haptictoggle

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.content.pm.PackageManager
import android.Manifest
import android.os.Build

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        title = "Haptic Toggle"
        
        Toast.makeText(this, "Tap tile/widget to toggle haptic feedback", Toast.LENGTH_LONG).show()
    }
}
