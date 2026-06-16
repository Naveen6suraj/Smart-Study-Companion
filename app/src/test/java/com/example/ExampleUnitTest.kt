package com.example

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun auditReleaseArtifacts() {
    // Note: files are in the /app directory since relative path for tests starts in /app
    val apkDebug = File("SmartStudy-v1.0.0-debug.apk")
    val apkRelease = File("SmartStudy-v1.0.0-release.apk")
    val aabRelease = File("SmartStudy-v1.0.0-release.aab")

    println("=== PRODUCTION ARTIFACTS AUDIT ===")
    listOf(apkDebug, apkRelease, aabRelease).forEach { file ->
      if (file.exists()) {
        val sizeKB = file.length() / 1024.0
        val sizeMB = sizeKB / 1024.0
        val md5 = getMD5(file)
        val lastModified = SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date(file.lastModified()))
        println("File: ${file.name}")
        println("  Path: ${file.absolutePath}")
        println("  Exists: true")
        println("  Size: ${String.format("%.2f", sizeMB)} MB (${file.length()} bytes)")
        println("  MD5: $md5")
        println("  Timestamp: $lastModified")
      } else {
        println("File: ${file.name}")
        println("  Exists: false (at path: ${file.absolutePath})")
      }
    }
    println("==================================")
  }

  private fun getMD5(file: File): String {
    val digest = MessageDigest.getInstance("MD5")
    val buffer = ByteArray(8192)
    file.inputStream().use { input ->
      var bytesRead: Int
      while (input.read(buffer).also { bytesRead = it } != -1) {
        digest.update(buffer, 0, bytesRead)
      }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
  }
}
