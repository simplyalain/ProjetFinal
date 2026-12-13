package com.example.flightsearch.util

import java.security.GeneralSecurityException
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hachage des mots de passe avec PBKDF2 et un sel aléatoire par utilisateur.
 * Le mot de passe en clair n'est jamais enregistré.
 *
 * Le hachage enregistré a la forme "etiquette:hex" ; l'étiquette indique l'algorithme utilisé
 * (PBKDF2WithHmacSHA256 n'existe qu'à partir d'Android 8 / API 26, SHA1 sert de secours).
 */
object MotDePasse {

    private const val ITERATIONS = 100_000
    private const val LONGUEUR_CLE_BITS = 256
    private const val LONGUEUR_SEL_OCTETS = 16
    private const val SEPARATEUR = ":"

    private const val ETIQUETTE_SHA256 = "s256"
    private const val ETIQUETTE_SHA1 = "s1"

    private val ALGORITHMES = mapOf(
        ETIQUETTE_SHA256 to "PBKDF2WithHmacSHA256",
        ETIQUETTE_SHA1 to "PBKDF2WithHmacSHA1"
    )

    fun genererSel(): String {
        val sel = ByteArray(LONGUEUR_SEL_OCTETS)
        SecureRandom().nextBytes(sel)
        return versHex(sel)
    }

    fun hacher(motDePasse: String, sel: String): String {
        val etiquette = choisirEtiquette()
        return etiquette + SEPARATEUR + calculer(motDePasse, sel, ALGORITHMES.getValue(etiquette))
    }

    fun verifier(motDePasse: String, sel: String, hashStocke: String): Boolean {
        val parties = hashStocke.split(SEPARATEUR, limit = 2)
        if (parties.size != 2) return false
        val algorithme = ALGORITHMES[parties[0]] ?: return false
        val calcule = try {
            calculer(motDePasse, sel, algorithme)
        } catch (e: GeneralSecurityException) {
            return false
        }
        // Comparaison en temps constant
        return MessageDigest.isEqual(calcule.toByteArray(), parties[1].toByteArray())
    }

    private fun choisirEtiquette(): String =
        try {
            SecretKeyFactory.getInstance(ALGORITHMES.getValue(ETIQUETTE_SHA256))
            ETIQUETTE_SHA256
        } catch (e: NoSuchAlgorithmException) {
            ETIQUETTE_SHA1
        }

    private fun calculer(motDePasse: String, selHex: String, algorithme: String): String {
        val specification = PBEKeySpec(
            motDePasse.toCharArray(),
            hexVersOctets(selHex),
            ITERATIONS,
            LONGUEUR_CLE_BITS
        )
        try {
            val octets = SecretKeyFactory.getInstance(algorithme).generateSecret(specification).encoded
            return versHex(octets)
        } finally {
            specification.clearPassword()
        }
    }

    private fun versHex(octets: ByteArray): String =
        octets.joinToString("") { "%02x".format(it) }

    private fun hexVersOctets(hex: String): ByteArray =
        ByteArray(hex.length / 2) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
}
