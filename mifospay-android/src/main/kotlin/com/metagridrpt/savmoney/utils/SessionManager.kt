package com.metagridrpt.savmoney.utils

import android.content.Context
import android.provider.Settings
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

object SessionManager {
    private val deviceLoggingOut = mutableMapOf<String, Boolean>()

    /**
     * Get Device ID using Android ID
     */
    fun getDeviceId(context: Context): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }

    /**
     * Set this device as the active device
     */
    fun setActiveDevice(userId: String, context: Context) {
        val deviceId = getDeviceId(context)
        val database = FirebaseDatabase.getInstance()

        // Reset any logout flags
        deviceLoggingOut[userId] = false

        database.getReference("users/$userId/activeDeviceId").setValue(deviceId)
            .addOnSuccessListener {
                Log.d("SessionManager", "Set device $deviceId as active for user $userId")
            }
            .addOnFailureListener { error ->
                Log.e("SessionManager", "Failed to set active device: ${error.message}")
            }
    }

    /**
     * Clear active device on manual logout
     */
    fun clearActiveDevice(userId: String, context: Context) {
        val deviceId = getDeviceId(context)
        val database = FirebaseDatabase.getInstance()

        // Check if this device is the active one
        database.getReference("users/$userId/activeDeviceId").get()
            .addOnSuccessListener { snapshot ->
                val currentActiveId = snapshot.getValue(String::class.java)

                if (currentActiveId == deviceId) {
                    database.getReference("users/$userId/activeDeviceId").removeValue()
                    Log.d("SessionManager", "Cleared active device for user $userId")
                }
            }
    }

    /**
     * Observe if this device should stay logged in
     */
    @Composable
    fun ObserveSession(userId: String, onForceLogout: () -> Unit) {
        val context = LocalContext.current
        val deviceId = remember { getDeviceId(context) }
        val database = FirebaseDatabase.getInstance()
        val alreadyLoggedOut = remember { mutableMapOf<String, Boolean>() }
        val isFirstEvent = remember { mutableMapOf<String, Boolean>() }

        if (isFirstEvent[userId] == null) isFirstEvent[userId] = true

        if (deviceLoggingOut[userId] == true) return

        DisposableEffect(userId) {
            val activeDeviceRef = database.getReference("users/$userId/activeDeviceId")
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val activeId = snapshot.getValue(String::class.java)

                    Log.d("SessionManager", "activeDeviceId update: $activeId for $deviceId")

                    // Guard: skip the first event for this user if it matches this device!
                    if (isFirstEvent[userId] == true) {
                        isFirstEvent[userId] = false
                        if (activeId == deviceId) return
                    }

                    if (activeId != null && activeId != deviceId && !alreadyLoggedOut.getOrDefault(
                            userId,
                            false,
                        )
                    ) {
                        Log.d("SessionManager", "THIS DEVICE NEEDS TO LOGOUT: $deviceId")
                        alreadyLoggedOut[userId] = true
                        deviceLoggingOut[userId] = true
                        try {
                            activeDeviceRef.removeEventListener(this)
                        } catch (_: Exception) {
                        }
                        onForceLogout()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("SessionManager", "Firebase listener cancelled: ${error.message}")
                }
            }
            try {
                activeDeviceRef.addValueEventListener(listener)
            } catch (e: Exception) {
                Log.e("SessionManager", "Failed to add listener: ${e.message}")
            }
            onDispose {
                try {
                    activeDeviceRef.removeEventListener(listener)
                } catch (e: Exception) {
                    Log.e("SessionManager", "Error removing listener: ${e.message}")
                }
            }
        }
    }
}
