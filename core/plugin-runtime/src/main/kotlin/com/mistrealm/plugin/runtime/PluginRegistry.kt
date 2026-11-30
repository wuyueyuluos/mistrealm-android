package com.mistrealm.plugin.runtime

import com.mistrealm.plugin.api.MistRealmPlugin

/** Registry for built-in/trusted plugins. Third-party script execution is not enabled in Alpha. */
class PluginRegistry {
    private val plugins = linkedMapOf<String, MistRealmPlugin>()

    fun register(plugin: MistRealmPlugin) {
        require(plugin.manifest.id.isNotBlank()) { "Plugin id must not be blank" }
        require(plugin.manifest.id !in plugins) { "Plugin already registered: ${plugin.manifest.id}" }
        plugins[plugin.manifest.id] = plugin
    }

    fun all(): List<MistRealmPlugin> = plugins.values.toList()
    fun find(id: String): MistRealmPlugin? = plugins[id]
    fun unregister(id: String) { plugins.remove(id)?.onUnload() }
}
