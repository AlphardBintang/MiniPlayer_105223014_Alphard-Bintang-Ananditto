package com.alphard.miniplayer

import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment

class SoundFragment : Fragment() {
    private lateinit var soundPool: SoundPool
    private var soundShoot = 0
    private var soundBoom = 0
    private var soundCoin = 0
    private var isLoaded = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_sound, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val audioAttr = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(audioAttr)
            .build()

        // Load file audio ke memory
        soundShoot = soundPool.load(requireContext(), R.raw.shoot, 1)
        soundBoom = soundPool.load(requireContext(), R.raw.boom, 1)
        soundCoin = soundPool.load(requireContext(), R.raw.coin, 1)

        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) isLoaded = true
        }

        view.findViewById<Button>(R.id.btnShoot).setOnClickListener { if (isLoaded) playSound(soundShoot) }
        view.findViewById<Button>(R.id.btnBoom).setOnClickListener { if (isLoaded) playSound(soundBoom) }
        view.findViewById<Button>(R.id.btnCoin).setOnClickListener { if (isLoaded) playSound(soundCoin) }

        view.findViewById<Button>(R.id.btnSimultan).setOnClickListener {
            if (isLoaded) {
                playSound(soundShoot)
                playSound(soundBoom)
                playSound(soundCoin)
            }
        }
    }

    private fun playSound(soundId: Int) {
        soundPool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        soundPool.release() // Wajib dibebaskan
    }
}