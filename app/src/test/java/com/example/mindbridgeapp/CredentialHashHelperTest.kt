package com.example.mindbridgeapp

import com.example.mindbridgeapp.feature.auth.data.datasource.CredentialHashHelper
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CredentialHashHelperTest {

    @Test
    fun hashAndVerifyPassword_matchesCorrectPasswordAndRejectsWrongPassword() {
        val salt = ByteArray(16) { it.toByte() }
        val saltHex = CredentialHashHelper.toHex(salt)
        val hash = CredentialHashHelper.hashPassword("Password123!", salt)

        assertTrue(CredentialHashHelper.verifyPassword("Password123!", saltHex, hash))
        assertFalse(CredentialHashHelper.verifyPassword("WrongPassword", saltHex, hash))
    }

    @Test
    fun hashPassword_producesDifferentHashesWithDifferentSalts() {
        val saltA = ByteArray(16) { 1 }
        val saltB = ByteArray(16) { 2 }

        val hashA = CredentialHashHelper.hashPassword("Password123!", saltA)
        val hashB = CredentialHashHelper.hashPassword("Password123!", saltB)

        assertNotEquals(hashA, hashB)
    }
}
