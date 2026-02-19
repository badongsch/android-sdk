package com.oraclex.sdk

import android.app.Activity
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.*

/**
 * OracleX SDK 메인 진입점
 *
 * 사용법:
 * ```
 * OracleX.init(context, appKey = "YOUR_APP_KEY")
 * OracleX.setRewardCallback { txnId, offerId, point -> ... }
 * OracleX.show(activity, userId = "user_123")
 * ```
 */
object OracleX {

    private var config: OracleXConfig? = null
    private var rewardCallback: ((txnId: String, offerId: String, point: Int) -> Unit)? = null
    private var errorCallback: ((code: Int, message: String) -> Unit)? = null

    /**
     * SDK 초기화
     * @param context Application Context
     * @param appKey 발급받은 앱 키
     * @param block 추가 설정 (선택)
     */
    fun init(context: Context, appKey: String, block: (OracleXConfig.Builder.() -> Unit)? = null) {
        val builder = OracleXConfig.Builder(appKey)
        block?.invoke(builder)
        config = builder.build()
    }

    /**
     * 오퍼월 표시
     * @param activity 현재 Activity
     * @param userId 앱 사용자 ID
     */
    fun show(activity: Activity, userId: String) {
        val cfg = config ?: throw OracleXException(OracleXErrorCode.APP_KEY_NOT_SET)
        if (userId.isBlank()) throw OracleXException(OracleXErrorCode.USER_ID_NOT_SET)

        if (cfg.collectAdId) {
            // 백그라운드에서 ADID 수집 후 오퍼월 표시
            CoroutineScope(Dispatchers.IO).launch {
                val adIdInfo = AdIdHelper.getAdIdInfo(activity.applicationContext)
                withContext(Dispatchers.Main) {
                    launchOfferwall(activity, userId, adIdInfo)
                }
            }
        } else {
            launchOfferwall(activity, userId, AdIdInfo(adId = "", lat = true))
        }
    }

    private fun launchOfferwall(activity: Activity, userId: String, adIdInfo: AdIdInfo) {
        val intent = Intent(activity, OfferwallActivity::class.java).apply {
            putExtra(OfferwallActivity.EXTRA_USER_ID, userId)
            putExtra(OfferwallActivity.EXTRA_ADID, adIdInfo.adId)
            putExtra(OfferwallActivity.EXTRA_LAT, adIdInfo.lat)
        }
        activity.startActivity(intent)
    }

    /**
     * 보상 콜백 등록
     */
    fun setRewardCallback(callback: (txnId: String, offerId: String, point: Int) -> Unit) {
        rewardCallback = callback
    }

    /**
     * 에러 콜백 등록
     */
    fun setErrorCallback(callback: (code: Int, message: String) -> Unit) {
        errorCallback = callback
    }

    internal fun getConfig(): OracleXConfig =
        config ?: throw OracleXException(OracleXErrorCode.APP_KEY_NOT_SET)

    internal fun notifyReward(txnId: String, offerId: String, point: Int) {
        rewardCallback?.invoke(txnId, offerId, point)
    }

    internal fun notifyError(code: Int, message: String) {
        errorCallback?.invoke(code, message)
    }
}
