package com.vasmarfas.notivisor.core.adb

import android.content.Context
import dadb.AdbKeyPair
import java.io.File
import java.security.KeyFactory
import java.security.KeyPair
import java.security.PrivateKey
import java.security.cert.Certificate
import java.security.cert.CertificateFactory
import java.security.interfaces.RSAPrivateCrtKey
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.RSAPublicKeySpec
import java.util.Base64
import java.util.Date

object AdbIdentity {

    private const val RSA_PRIVATE = "adbkey"
    private const val RSA_PUBLIC = "adbkey.pub"
    private const val TLS_KEY = "adb_tls_private.key"
    private const val TLS_CERT = "adb_tls_cert.der"

    data class Material(val privateKey: PrivateKey, val certificate: Certificate)

    private var shared: Material? = null

    @Synchronized
    fun keyPair(context: Context): AdbKeyPair {
        val privateKey = File(context.filesDir, RSA_PRIVATE)
        val publicKey = File(context.filesDir, RSA_PUBLIC)
        if (!privateKey.exists() || !publicKey.exists()) {
            AdbKeyPair.generate(privateKey, publicKey)
        }
        return AdbKeyPair.read(privateKey, publicKey)
    }

    @Synchronized
    fun identities(context: Context): List<Material> {
        val paired = readTls(File(context.filesDir, TLS_KEY), File(context.filesDir, TLS_CERT))
        val own = shared ?: certify(rsaPair(context)).also { shared = it }
        return listOfNotNull(paired.takeIf { it?.certificate?.publicKey != own.certificate.publicKey }, own)
    }

    private fun readTls(keyFile: File, certFile: File): Material? {
        if (!keyFile.exists() || !certFile.exists()) return null
        return runCatching {
            val key = KeyFactory.getInstance("RSA")
                .generatePrivate(PKCS8EncodedKeySpec(keyFile.readBytes()))
            val cert = certFile.inputStream().use {
                CertificateFactory.getInstance("X.509").generateCertificate(it)
            }
            Material(key, cert)
        }.getOrNull()
    }

    private fun rsaPair(context: Context): KeyPair {
        keyPair(context)
        val encoded = File(context.filesDir, RSA_PRIVATE).readLines()
            .filterNot { it.startsWith("-----") }
            .joinToString("")
        val factory = KeyFactory.getInstance("RSA")
        val private = factory.generatePrivate(PKCS8EncodedKeySpec(Base64.getDecoder().decode(encoded)))
                as RSAPrivateCrtKey
        return KeyPair(factory.generatePublic(RSAPublicKeySpec(private.modulus, private.publicExponent)), private)
    }

    private fun certify(pair: KeyPair) = Material(pair.private, AdbCertificate.create(pair, Date()))
}
