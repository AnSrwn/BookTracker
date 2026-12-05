package com.sauerwein.booktracker.data.platform

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFMutableDictionaryRef
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSUserDefaults
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.SecItemUpdate
import platform.Security.errSecItemNotFound
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData
import platform.posix.memcpy

/**
 * Keychain items of this app, readable after the first unlock and never synced to other devices.
 * Keychain items outlive an uninstall, so the first start after an install deletes them.
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class IosSecureStore : SecureStore {
    init {
        val defaults = NSUserDefaults.standardUserDefaults
        if (!defaults.boolForKey(INSTALLED_FLAG)) {
            delete(key = null)
            defaults.setBool(true, forKey = INSTALLED_FLAG)
        }
    }

    override fun read(key: String): String? =
        memScoped {
            val query = query(key)
            CFDictionaryAddValue(query, kSecReturnData, kCFBooleanTrue)
            CFDictionaryAddValue(query, kSecMatchLimit, kSecMatchLimitOne)

            val result = alloc<CFTypeRefVar>()
            val status = SecItemCopyMatching(query, result.ptr)
            CFRelease(query)
            if (status == errSecItemNotFound) return null
            check(status == errSecSuccess) { "Keychain read failed: $status" }

            (CFBridgingRelease(result.value) as? NSData)?.toByteArray()?.decodeToString()
        }

    override fun write(
        key: String,
        value: String,
    ) {
        val data = value.encodeToByteArray().toNSData()

        // Updated in place, so a failed write keeps the old value
        val query = query(key)
        val changes = newDictionary()
        changes.putObject(kSecValueData, data)
        var status = SecItemUpdate(query, changes)
        CFRelease(changes)
        CFRelease(query)

        if (status == errSecItemNotFound) {
            val item = query(key)
            item.putObject(kSecValueData, data)
            CFDictionaryAddValue(item, kSecAttrAccessible, kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly)

            status = SecItemAdd(item, null)
            CFRelease(item)
        }

        check(status == errSecSuccess) { "Keychain write failed: $status" }
    }

    override fun delete(key: String) = delete(key as String?)

    /** Without a [key], deletes every item of this app. */
    private fun delete(key: String?) {
        val query = query(key)
        SecItemDelete(query)
        CFRelease(query)
    }

    private fun query(key: String?): CFMutableDictionaryRef {
        val query = newDictionary()
        CFDictionaryAddValue(query, kSecClass, kSecClassGenericPassword)
        query.putObject(kSecAttrService, SERVICE)
        if (key != null) query.putObject(kSecAttrAccount, key)

        return query
    }

    private fun newDictionary(): CFMutableDictionaryRef =
        checkNotNull(
            CFDictionaryCreateMutable(null, 0, kCFTypeDictionaryKeyCallBacks.ptr, kCFTypeDictionaryValueCallBacks.ptr),
        )

    private fun CFMutableDictionaryRef.putObject(
        key: CFStringRef?,
        value: Any,
    ) {
        val ref: CFTypeRef? = CFBridgingRetain(value)
        CFDictionaryAddValue(this, key, ref)
        CFRelease(ref)
    }

    private fun ByteArray.toNSData(): NSData = usePinned { NSData.create(bytes = it.addressOf(0), length = size.convert()) }

    private fun NSData.toByteArray(): ByteArray {
        val bytes = ByteArray(length.convert())
        if (bytes.isNotEmpty()) bytes.usePinned { memcpy(it.addressOf(0), this.bytes, length) }

        return bytes
    }

    private companion object {
        const val SERVICE = "com.sauerwein.booktracker.secure"

        const val INSTALLED_FLAG = "secureStoreInstalled"
    }
}
