package com.example.core.util

import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object SecurityUtils {

    private const val HMAC_ALGORITHM = "HmacSHA256"
    // Secure salt/key for bypass signatures. In a commercial product, this can be combined with user secret.
    private const val SECURE_SALT = "NoEscapeGuardianSystemSaltSecretKey2026"

    /**
     * Generates an 8-character secure token linked to specific query attributes:
     * userId, deviceId, targetApp, durationMinutes, timestamp
     */
    fun generateBypassToken(
        userId: String,
        deviceId: String,
        targetApp: String,
        durationMinutes: Int,
        timestamp: Long
    ): String {
        val payload = "$userId|$deviceId|$targetApp|$durationMinutes|$timestamp"
        return try {
            val keySpec = SecretKeySpec(SECURE_SALT.toByteArray(), HMAC_ALGORITHM)
            val mac = Mac.getInstance(HMAC_ALGORITHM)
            mac.init(keySpec)
            val rawHmac = mac.doFinal(payload.toByteArray())
            
            // Convert to Hex and extract 8 characters for a clean, user-friendly token
            val hex = rawHmac.joinToString("") { "%02x".format(it) }
            val cleanHex = hex.uppercase()
            
            // Format as NE-XXXX-XXXX (e.g., NE-AB3D-F8A2)
            "NE-${cleanHex.substring(0, 4)}-${cleanHex.substring(4, 8)}"
        } catch (e: Exception) {
            // Fallback token using SHA-256
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(payload.toByteArray())
            val hex = hash.joinToString("") { "%02x".format(it) }.uppercase()
            "NE-${hex.substring(0, 4)}-${hex.substring(4, 8)}"
        }
    }

    /**
     * Validates if the bypass token matches the given attributes.
     */
    fun validateBypassToken(
        token: String,
        userId: String,
        deviceId: String,
        targetApp: String,
        durationMinutes: Int,
        timestamp: Long,
        expirationMinutes: Int = 15 // Valid for 15 minutes from generation
    ): Boolean {
        val currentTime = System.currentTimeMillis()
        val timeDifferenceMinutes = (currentTime - timestamp) / (1000 * 60)
        
        if (timeDifferenceMinutes > expirationMinutes) {
            return false // Token expired
        }

        val expectedToken = generateBypassToken(userId, deviceId, targetApp, durationMinutes, timestamp)
        return token.trim().uppercase() == expectedToken.trim().uppercase()
    }
}
