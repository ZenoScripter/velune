package com.velune.app.nexus.update

import com.velune.app.nexus.core.VeluneFailureType
import com.velune.app.nexus.core.VeluneResult
import java.io.ByteArrayInputStream
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.Signature
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneUpdateCoreTest {
    @Test
    fun selectsNativeAbiBeforeUniversal() {
        val selected = VeluneUpdateSelector.selectArtifact(
            artifacts = listOf(
                VeluneUpdateArtifact("velune-universal-release.apk", "https://a/u.apk", abi = "universal"),
                VeluneUpdateArtifact("velune-arm64-v8a-release.apk", "https://a/a.apk", abi = "arm64-v8a")
            ),
            sdk = 35,
            supportedAbis = listOf("arm64-v8a", "armeabi-v7a")
        )
        assertEquals("velune-arm64-v8a-release.apk", selected?.name)
    }

    @Test
    fun stableVersionBeatsPrereleaseWithSameNumbers() {
        assertTrue(VeluneVersionComparator.compare("2.3.16", "2.3.16-beta2") > 0)
        assertTrue(VeluneVersionComparator.compare("2.3.17-beta2", "2.3.16") > 0)
        assertTrue(VeluneVersionComparator.compare("2.3.16-beta2", "2.3.16-beta1") > 0)
        assertTrue(VeluneVersionComparator.compare("2.3.16-rc1", "2.3.16-beta9") > 0)
    }

    @Test
    fun infersAbiFromFilenameAndRejectsIncompatibleArtifacts() {
        val inferred = VeluneUpdateSelector.selectArtifact(
            artifacts = listOf(VeluneUpdateArtifact("velune-arm64-v8a-release.apk", "https://a/a.apk")),
            sdk = 35,
            supportedAbis = listOf("arm64-v8a")
        )
        assertEquals("velune-arm64-v8a-release.apk", inferred?.name)
        val incompatible = VeluneUpdateSelector.selectArtifact(
            artifacts = listOf(VeluneUpdateArtifact("velune-arm64-v8a-release.apk", "https://a/a.apk")),
            sdk = 35,
            supportedAbis = listOf("x86_64")
        )
        assertEquals(null, incompatible)
    }

    @Test
    fun rolloutIsDeterministic() {
        val first = VeluneUpdateSelector.rolloutBucket("device-1")
        assertEquals(first, VeluneUpdateSelector.rolloutBucket("device-1"))
        assertFalse(VeluneUpdateSelector.isEligibleForRollout("device-1", 0))
        assertTrue(VeluneUpdateSelector.isEligibleForRollout("device-1", 100))
    }

    @Test
    fun rejectsArtifactWithoutDigestOrSignature() {
        val result = VeluneUpdateVerifier.verifyArtifact(
            input = ByteArrayInputStream("untrusted".toByteArray()),
            artifact = VeluneUpdateArtifact(
                name = "velune-universal-release.apk",
                downloadUrl = "https://example.com/velune.apk"
            ),
            inspection = VeluneArtifactInspection(
                packageName = "com.velune.app",
                signerSha256 = "signer",
                sdk = 35,
                abi = "arm64-v8a"
            ),
            expectedPackageName = "com.velune.app"
        )
        val failure = result as VeluneResult.Failure
        assertEquals(VeluneFailureType.SECURITY, failure.type)
        assertFalse(failure.retryable)
        assertTrue(failure.message.contains("SHA-256 or signature"))
    }

    @Test
    fun rejectsDetachedSignatureWithoutPublicKey() {
        val result = VeluneUpdateVerifier.verifyArtifact(
            input = ByteArrayInputStream("untrusted".toByteArray()),
            artifact = VeluneUpdateArtifact(
                name = "velune-universal-release.apk",
                downloadUrl = "https://example.com/velune.apk",
                signatureBase64 = Base64.getEncoder().encodeToString(byteArrayOf(1, 2, 3))
            ),
            inspection = VeluneArtifactInspection(
                packageName = "com.velune.app",
                signerSha256 = "signer",
                sdk = 35,
                abi = "arm64-v8a"
            ),
            expectedPackageName = "com.velune.app"
        )
        val failure = result as VeluneResult.Failure
        assertEquals(VeluneFailureType.SECURITY, failure.type)
        assertFalse(failure.retryable)
        assertTrue(failure.message.contains("public key"))
    }

    @Test
    fun verifiesManifestAndArtifact() {
        val keyPair = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair()
        val bytes = "velune-apk".toByteArray()
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        val artifactSignature = Signature.getInstance("SHA256withECDSA").run {
            initSign(keyPair.private)
            update(bytes)
            Base64.getEncoder().encodeToString(sign())
        }
        val artifact = VeluneUpdateArtifact(
            name = "velune-arm64-v8a-release.apk",
            downloadUrl = "https://example.com/velune.apk",
            sizeBytes = bytes.size.toLong(),
            abi = "arm64-v8a",
            minSdk = 26,
            sha256 = hash,
            signatureBase64 = artifactSignature
        )
        val unsignedManifest = VeluneUpdateManifest(
            channel = VeluneUpdateChannel.STABLE,
            versionCode = 2_030_017L,
            versionName = "2.3.17",
            packageName = "com.velune.app",
            artifacts = listOf(artifact)
        )
        val manifestSignature = Signature.getInstance("SHA256withECDSA").run {
            initSign(keyPair.private)
            update(unsignedManifest.canonicalPayload())
            Base64.getEncoder().encodeToString(sign())
        }
        val manifest = unsignedManifest.copy(signatureBase64 = manifestSignature)
        val publicKey = Base64.getEncoder().encodeToString(keyPair.public.encoded)

        assertTrue(VeluneUpdateVerifier.verifyManifestSignature(manifest, publicKey) is VeluneResult.Success)
        val verified = VeluneUpdateVerifier.verifyArtifact(
            input = ByteArrayInputStream(bytes),
            artifact = artifact,
            inspection = VeluneArtifactInspection(
                packageName = "com.velune.app",
                signerSha256 = "signer",
                sdk = 35,
                abi = "arm64-v8a"
            ),
            expectedPackageName = "com.velune.app",
            publicKeyBase64 = publicKey
        )
        assertTrue(verified is VeluneResult.Success)
    }
}
