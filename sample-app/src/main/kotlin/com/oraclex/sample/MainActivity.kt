package com.oraclex.sample

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.oraclex.sdk.OracleX

class MainActivity : AppCompatActivity() {

    private lateinit var tvRewardLog: TextView
    private lateinit var cbCollectAdId: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvRewardLog = findViewById(R.id.tvRewardLog)
        cbCollectAdId = findViewById(R.id.cbCollectAdId)

        initSdk()

        findViewById<Button>(R.id.btnOpenOfferwall).setOnClickListener {
            OracleX.show(this, userId = "test_user_001")
        }
    }

    private fun initSdk() {
        OracleX.init(this, appKey = "TEST_APP_KEY") {
            isDev = true
            collectAdId = cbCollectAdId.isChecked
        }

        OracleX.setRewardCallback { txnId, offerId, point ->
            runOnUiThread {
                val msg = "[보상] txnId=$txnId, offerId=$offerId, +${point}P"
                Log.d("OracleX", msg)
                Toast.makeText(this, "보상 ${point}포인트 적립!", Toast.LENGTH_SHORT).show()
                appendLog(msg)
            }
        }

        OracleX.setErrorCallback { code, message ->
            runOnUiThread {
                val msg = "[에러] code=$code, message=$message"
                Log.e("OracleX", msg)
                appendLog(msg)
                AlertDialog.Builder(this)
                    .setTitle("오류 발생")
                    .setMessage("[$code] $message")
                    .setPositiveButton("확인", null)
                    .show()
            }
        }

        cbCollectAdId.setOnCheckedChangeListener { _, isChecked ->
            OracleX.init(this, appKey = "TEST_APP_KEY") {
                isDev = true
                collectAdId = isChecked
            }
            appendLog(if (isChecked) "ADID 수집 활성화" else "ADID 수집 비활성화")
        }
    }

    private fun appendLog(message: String) {
        val current = tvRewardLog.text.toString()
        val updated = if (current == "보상 대기 중...") message else "$current\n$message"
        tvRewardLog.text = updated
    }
}
