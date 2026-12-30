package com.ambget.app.data.security

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val ALGORITHM = "PBKDF2WithHmacSHA1"
    private const val ITERATIONS = 10000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16

    data class HashResult(
        val hash: String,
        val salt: String
    )

    suspend fun hashPassword(password: String): HashResult = withContext(Dispatchers.Default) {
        val random = SecureRandom()
        val saltBytes = ByteArray(SALT_LENGTH)
        random.nextBytes(saltBytes)

        val hashBytes = pbkdf2(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH)

        val saltString = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hashString = Base64.encodeToString(hashBytes, Base64.NO_WRAP)

        HashResult(hash = hashString, salt = saltString)
    }

    suspend fun verifyPassword(password: String, hash: String, salt: String): Boolean = withContext(Dispatchers.Default) {
        try {
            val saltBytes = Base64.decode(salt, Base64.NO_WRAP)
            val expectedHashBytes = Base64.decode(hash, Base64.NO_WRAP)

            val actualHashBytes = pbkdf2(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH)

            if (actualHashBytes.size != expectedHashBytes.size) return@withContext false

            var diff = 0
            for (i in actualHashBytes.indices) {
                diff = diff or (actualHashBytes[i].toInt() xor expectedHashBytes[i].toInt())
            }
            diff == 0
        } catch (e: Exception) {
            false
        }
    }

    private fun pbkdf2(password: CharArray, salt: ByteArray, iterations: Int, keyLength: Int): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, keyLength)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        return factory.generateSecret(spec).encoded
    }
}
