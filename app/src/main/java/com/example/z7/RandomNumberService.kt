package com.example.z7
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import kotlinx.coroutines.*

class RandomNumberService : Service() {
    private val binder = RandomBinder()
    private var currentNumber = 0
    private var isGenerating = false
    private var generationJob: Job? = null
    private var numberListener: NumberListener? = null
    interface NumberListener {
        fun onNumberGenerated(number: Int)
    }

    inner class RandomBinder : Binder() {
        fun getService(): RandomNumberService = this@RandomNumberService
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("RandomService", "Service created")
    }

    fun startGenerating() {
        if (isGenerating) return

        isGenerating = true
        Log.d("RandomService", "Start generating numbers")

        generationJob = CoroutineScope(Dispatchers.IO).launch {
            while (isGenerating) {
                currentNumber = (0..100).random()
                Log.d("RandomService", "Generated: $currentNumber")
                withContext(Dispatchers.Main) {
                    numberListener?.onNumberGenerated(currentNumber)
                }
                delay(1000)
            }
        }
    }
    fun stopGenerating() {
        Log.d("RandomService", "Stop generating numbers")
        isGenerating = false
        generationJob?.cancel()
        generationJob = null
    }

    fun getCurrentNumber(): Int = currentNumber

    fun registerListener(listener: NumberListener) {
        numberListener = listener
        listener.onNumberGenerated(currentNumber)
    }

    fun unregisterListener() {
        numberListener = null
    }

    override fun onBind(intent: Intent): IBinder {
        Log.d("RandomService", "Service bound")
        return binder
    }

    override fun onUnbind(intent: Intent): Boolean {
        Log.d("RandomService", "Service unbound")
        stopGenerating()
        numberListener = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("RandomService", "Service destroyed")
        stopGenerating()
        numberListener = null
    }
}