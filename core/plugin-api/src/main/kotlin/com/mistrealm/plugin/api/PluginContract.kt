package com.mistrealm.plugin.api

/** Capability-limited public contract for MistRealm extensions. */
data class PluginManifest(
    val id: String,
    val name: String,
    val version: String,
    val description: String = "",
    val requestedCapabilities: Set<PluginCapability> = emptySet()
)

enum class PluginCapability {
    READ_ACTIVE_CHARACTER, READ_CHAT_CONTEXT, ADD_CHAT_MESSAGE,
    REGISTER_SETTINGS_PAGE, REGISTER_MESSAGE_DECORATOR
}

interface MistRealmPlugin {
    val manifest: PluginManifest
    fun onLoad(context: PluginContext)
    fun onUnload()
}

interface PluginContext {
    fun log(message: String)
    fun isCapabilityGranted(capability: PluginCapability): Boolean
}
