package com.example.lab2

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.lab2.model.SnackRepo

class ShippingWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // 1. Descarga la lista de configuraciones desde internet
            val configList = RetrofitClient.instance.getShippingConfig()

            if (configList.isNotEmpty()) {
                val remoteConfig = configList.first()

                // 2. Inyecta los valores en el repositorio central
                SnackRepo.updateRemoteConfig(
                    remoteConfig.shippingCost,
                    remoteConfig.taxPercentage
                )
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure() // Si el servidor se cae, la app sigue con sus valores locales
        }
    }
}