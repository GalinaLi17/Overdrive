package ru.itis.overdrive.core.data.security

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import ru.itis.overdrive.core.data.di.DefaultDispatcher
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject

/**
 * Хэширование паролей алгоритмом PBKDF2 (стандарт для хранения паролей).
 *
 * Для каждого пароля генерируется случайная «соль», поэтому одинаковые пароли
 * дают разные хэши. В базе хранится строка "соль:хэш" — сам пароль нигде не сохраняется.
 * Вычисление намеренно «тяжёлое» (много итераций), чтобы подбор пароля был долгим.
 */
class PasswordHasher @Inject constructor(
    @param:DefaultDispatcher private val dispatcher: CoroutineDispatcher,
) {

    suspend fun hash(password: String): String = withContext(dispatcher) {
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        "${encode(salt)}$SEPARATOR${encode(derive(password, salt))}"
    }

    suspend fun verify(password: String, stored: String): Boolean = withContext(dispatcher) {
        val parts = stored.split(SEPARATOR)
        parts.size == 2 && MessageDigest.isEqual(derive(password, decode(parts[0])), decode(parts[1]))
    }

    private fun derive(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun encode(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)

    private fun decode(text: String): ByteArray = Base64.getDecoder().decode(text)

    private companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val ITERATIONS = 100_000
        const val KEY_LENGTH_BITS = 256
        const val SALT_BYTES = 16
        const val SEPARATOR = ":"
    }
}
