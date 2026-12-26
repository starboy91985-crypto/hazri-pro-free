package com.starboyzind.hazripro.data

import com.starboyzind.hazripro.data.db.AdvanceEntity
import com.starboyzind.hazripro.data.db.AttendanceEntity
import com.starboyzind.hazripro.data.db.HazriDatabase
import com.starboyzind.hazripro.security.SecureStorage
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    suspend fun exportEncryptedBackup(
        db: HazriDatabase,
        secureStorage: SecureStorage
    ): String {
        val attendance = db.attendanceDao().getAll()
        val advances = db.advanceDao().getAll()

        val root = JSONObject().apply {
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())

            val attArray = JSONArray()
            for (a in attendance) {
                attArray.put(JSONObject().apply {
                    put("dateEpochDay", a.dateEpochDay)
                    put("inTimeMinutes", a.inTimeMinutes)
                    put("outTimeMinutes", a.outTimeMinutes)
                    put("lunchDeducted", a.lunchDeducted)
                    put("lunchMinutes", a.lunchMinutes)
                    put("workedMinutes", a.workedMinutes)
                    put("otMinutes", a.otMinutes)
                    put("status", a.status)
                    put("isManualStatus", a.isManualStatus)
                    put("basePay", a.basePay)
                    put("otPay", a.otPay)
                    put("totalPay", a.totalPay)
                    put("note", a.note)
                    put("updatedAtMillis", a.updatedAtMillis)
                })
            }
            put("attendance", attArray)

            val advArray = JSONArray()
            for (adv in advances) {
                advArray.put(JSONObject().apply {
                    put("dateEpochDay", adv.dateEpochDay)
                    put("amount", adv.amount)
                    put("note", adv.note)
                    put("createdAtMillis", adv.createdAtMillis)
                })
            }
            put("advances", advArray)
        }

        return secureStorage.encryptBackupPayload(root.toString())
    }

    suspend fun restoreEncryptedBackup(
        encryptedPayload: String,
        db: HazriDatabase,
        secureStorage: SecureStorage
    ): Boolean {
        val jsonStr = secureStorage.decryptBackupPayload(encryptedPayload.trim()) ?: return false
        return try {
            val root = JSONObject(jsonStr)
            val attArray = root.getJSONArray("attendance")
            val attList = mutableListOf<AttendanceEntity>()
            for (i in 0 until attArray.length()) {
                val o = attArray.getJSONObject(i)
                attList.add(
                    AttendanceEntity(
                        dateEpochDay = o.getLong("dateEpochDay"),
                        inTimeMinutes = o.getInt("inTimeMinutes"),
                        outTimeMinutes = o.getInt("outTimeMinutes"),
                        lunchDeducted = o.getBoolean("lunchDeducted"),
                        lunchMinutes = o.getInt("lunchMinutes"),
                        workedMinutes = o.getInt("workedMinutes"),
                        otMinutes = o.getInt("otMinutes"),
                        status = o.getString("status"),
                        isManualStatus = o.getBoolean("isManualStatus"),
                        basePay = o.getDouble("basePay"),
                        otPay = o.getDouble("otPay"),
                        totalPay = o.getDouble("totalPay"),
                        note = o.optString("note", ""),
                        updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                    )
                )
            }

            val advArray = root.getJSONArray("advances")
            val advList = mutableListOf<AdvanceEntity>()
            for (i in 0 until advArray.length()) {
                val o = advArray.getJSONObject(i)
                advList.add(
                    AdvanceEntity(
                        dateEpochDay = o.getLong("dateEpochDay"),
                        amount = o.getDouble("amount"),
                        note = o.optString("note", ""),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }

            db.attendanceDao().clearAll()
            db.advanceDao().clearAll()
            db.attendanceDao().upsertAll(attList)
            db.advanceDao().insertAll(advList)
            true
        } catch (_: Exception) {
            false
        }
    }
}
