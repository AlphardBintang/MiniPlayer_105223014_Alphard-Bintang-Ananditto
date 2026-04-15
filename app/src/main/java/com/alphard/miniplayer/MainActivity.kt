package com.alphard.miniplayer

import android.media.AudioManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Memastikan tombol volume hardware mengubah volume media (Global Volume Control)
        volumeControlStream = AudioManager.STREAM_MUSIC

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        // Set fragment default
        if (savedInstanceState == null) {
            loadFragment(PlayerFragment())
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_player -> loadFragment(PlayerFragment())
                R.id.nav_sound -> loadFragment(SoundFragment())
                R.id.nav_recorder -> loadFragment(RecorderFragment())
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment): Boolean {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
        return true
    }
}