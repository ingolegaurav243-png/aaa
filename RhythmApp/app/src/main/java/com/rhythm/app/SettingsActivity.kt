package com.rhythm.app

import android.os.Bundle
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val voiceSwitch: SwitchMaterial = findViewById(R.id.voiceSwitch)
        val alertGroup: RadioGroup = findViewById(R.id.alertStyleGroup)

        voiceSwitch.isChecked = AppSettings.voiceOn(this)
        alertGroup.check(if (AppSettings.alertStyle(this) == "small") R.id.radioSmall else R.id.radioFull)

        voiceSwitch.setOnCheckedChangeListener { _, checked -> AppSettings.setVoiceOn(this, checked) }
        alertGroup.setOnCheckedChangeListener { _, checkedId ->
            AppSettings.setAlertStyle(this, if (checkedId == R.id.radioSmall) "small" else "full")
        }

        findViewById<android.widget.ImageButton>(R.id.backBtn).setOnClickListener { finish() }
    }
}
