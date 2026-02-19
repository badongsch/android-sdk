package com.oraclex.sdk

import android.content.Context
import com.google.android.gms.ads.identifier.AdvertisingIdClient

internal data class AdIdInfo(
    val adId: String,
    val lat: Boolean   // true = 추적 제한
)

internal object AdIdHelper {
    /**
     * ADID 수집 - 반드시 백그라운드 스레드에서 호출
     */
    fun getAdIdInfo(context: Context): AdIdInfo {
        return try {
            val info = AdvertisingIdClient.getAdvertisingIdInfo(context)
            val isLat = info.isLimitAdTrackingEnabled
            AdIdInfo(
                adId = if (isLat) "" else (info.id ?: ""),
                lat = isLat
            )
        } catch (e: Exception) {
            // 수집 실패 시 LAT=1 처리 (안전한 기본값)
            AdIdInfo(adId = "", lat = true)
        }
    }
}
