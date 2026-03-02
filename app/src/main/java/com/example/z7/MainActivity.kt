package com.example.z7
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var tvNumber: TextView
    private lateinit var btnAction: Button
    private var randomService: RandomNumberService? = null
    private var isServiceBound = false
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as RandomNumberService.RandomBinder
            randomService = binder.getService()
            isServiceBound = true
            randomService?.registerListener(object : RandomNumberService.NumberListener {
                override fun onNumberGenerated(number: Int) {
                    runOnUiThread {
                        tvNumber.text = number.toString()
                    }
                }
            })
            randomService?.startGenerating()
            Toast.makeText(this@MainActivity, "Подключено к сервису", Toast.LENGTH_SHORT).show()
            updateUI()
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            randomService?.unregisterListener()
            randomService = null
            isServiceBound = false
            Toast.makeText(this@MainActivity, "Отключено от сервиса", Toast.LENGTH_SHORT).show()
            updateUI()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        tvNumber = findViewById(R.id.tvNumber)
        btnAction = findViewById(R.id.btnAction)
        tvNumber.text = "-"
        btnAction.setOnClickListener {
            if (isServiceBound) {
                disconnectFromService()
            } else {
                connectToService()
            }
        }
    }
    private fun connectToService() {
        val intent = Intent(this, RandomNumberService::class.java)
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }
    private fun disconnectFromService() {
        if (isServiceBound) {
            randomService?.stopGenerating()
            randomService?.unregisterListener()
            unbindService(serviceConnection)
            isServiceBound = false
            randomService = null
            tvNumber.text = "-"
            Toast.makeText(this, "Отключено от сервиса", Toast.LENGTH_SHORT).show()
            updateUI()
        }
    }

    private fun updateUI() {
        if (isServiceBound) {
            btnAction.text = "Отключиться"
        } else {
            btnAction.text = "Подключиться"
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        if (isServiceBound) {
            randomService?.stopGenerating()
            randomService?.unregisterListener()
            unbindService(serviceConnection)
            isServiceBound = false
        }
    }
}