package com.example.data.repository

import com.example.data.local.FitProDao
import com.example.data.local.PreferencesManager
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeightLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID

class AuthRepository(
    private val dao: FitProDao,
    private val prefs: PreferencesManager
) {
    val activeUserId: Flow<String?> = prefs.activeUserIdFlow

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserProfileEntity?> = prefs.activeUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(null) else dao.observeUserProfile(uid)
    }

    suspend fun signUp(
        fullName: String,
        email: String,
        password: String
    ): Result<UserProfileEntity> {
        return try {
            val trimmedName = fullName.trim()
            val trimmedEmail = email.trim().lowercase()
            if (trimmedName.length < 2) {
                return Result.failure(IllegalArgumentException("Please enter your full name."))
            }
            if (!trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
                return Result.failure(IllegalArgumentException("Please enter a valid email address."))
            }
            if (password.length < 6) {
                return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
            }
            val existing = dao.getUserByEmail(trimmedEmail)
            if (existing != null) {
                return Result.failure(IllegalStateException("An account with this email already exists."))
            }

            val salt = generateSalt()
            val hash = hashPassword(password, salt)
            val userId = "usr_${UUID.randomUUID().toString().take(12)}"
            val profile = UserProfileEntity(
                userId = userId,
                fullName = trimmedName,
                email = trimmedEmail,
                passwordHash = hash,
                salt = salt,
                authMethod = "LOCAL_EMAIL"
            )
            dao.upsertUserProfile(profile)
            dao.insertWeightLog(WeightLogEntity(userId = userId, weightKg = profile.weightKg, note = "Starting weight"))
            prefs.setActiveUserId(userId)
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<UserProfileEntity> {
        return try {
            val trimmedEmail = email.trim().lowercase()
            val existing = dao.getUserByEmail(trimmedEmail)
                ?: return Result.failure(IllegalArgumentException("No FITPRO account found for that email."))
            val candidateHash = hashPassword(password, existing.salt)
            if (candidateHash != existing.passwordHash) {
                return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
            }
            prefs.setActiveUserId(existing.userId)
            Result.success(existing)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun continueWithLocalAthleteProfile(
        displayName: String = "Alex Rivera",
        email: String = "athlete@fitpro.local"
    ): Result<UserProfileEntity> {
        return try {
            val existing = dao.getUserByEmail(email)
            if (existing != null) {
                prefs.setActiveUserId(existing.userId)
                return Result.success(existing)
            }
            val userId = "usr_athlete_local"
            val profile = UserProfileEntity(
                userId = userId,
                fullName = displayName,
                email = email,
                passwordHash = "",
                salt = "",
                authMethod = "LOCAL_PROFILE"
            )
            dao.upsertUserProfile(profile)
            dao.insertWeightLog(WeightLogEntity(userId = userId, weightKg = profile.weightKg, note = "Initial profile"))
            prefs.setActiveUserId(userId)
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(profile: UserProfileEntity): Result<Unit> {
        return try {
            dao.updateUserProfile(profile)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        prefs.setActiveUserId(null)
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
