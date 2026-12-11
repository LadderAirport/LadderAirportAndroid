package io.ladderairport.agent.util

import android.content.Context
import android.content.SharedPreferences

class PreferencesHelper(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("ladder_agent_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PANEL_URL = "panel_url"
        private const val KEY_NODE_ID = "node_id"
        private const val KEY_TOKEN = "token"
        private const val KEY_AUTO_START = "auto_start"
        private const val KEY_REPORT_SECS = "report_secs"
        private const val KEY_CONFIG_SECS = "config_secs"
        private const val KEY_ENROLLED = "enrolled"
        private const val KEY_CLIENT_SUB_URL = "client_sub_url"
    }

    val panelUrl: String
        get() = prefs.getString(KEY_PANEL_URL, "") ?: ""

    val nodeId: String
        get() = prefs.getString(KEY_NODE_ID, "") ?: ""

    var token: String
        get() = prefs.getString(KEY_TOKEN, "") ?: ""
        set(value) = prefs.edit().putString(KEY_TOKEN, value.trim()).apply()

    var autoStart: Boolean
        get() = prefs.getBoolean(KEY_AUTO_START, false)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_START, value).apply()

    var reportSecs: Int
        get() = prefs.getInt(KEY_REPORT_SECS, 15)
        set(value) = prefs.edit().putInt(KEY_REPORT_SECS, value).apply()

    var configSecs: Int
        get() = prefs.getInt(KEY_CONFIG_SECS, 60)
        set(value) = prefs.edit().putInt(KEY_CONFIG_SECS, value).apply()

    /** True after a successful enroll exchanged the one-time token for a control token. */
    var enrolled: Boolean
        get() = prefs.getBoolean(KEY_ENROLLED, false)
        set(value) = prefs.edit().putBoolean(KEY_ENROLLED, value).apply()

    /** Ladder subscription URL for the local sing-box VPN client. */
    var clientSubUrl: String
        get() = prefs.getString(KEY_CLIENT_SUB_URL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CLIENT_SUB_URL, value.trim()).apply()

    fun isEnrolledFor(info: PairingInfo): Boolean =
        enrolled && panelUrl == info.panelUrl && nodeId == info.nodeId && token == info.token

    fun savePairing(info: PairingInfo) {
        prefs.edit()
            .putBoolean(KEY_ENROLLED, isEnrolledFor(info))
            .putString(KEY_PANEL_URL, info.panelUrl)
            .putString(KEY_NODE_ID, info.nodeId)
            .putString(KEY_TOKEN, info.token)
            .apply()
    }

    fun isConfigured(): Boolean {
        return panelUrl.isNotBlank() && nodeId.isNotBlank() && token.isNotBlank()
    }

    fun isClientConfigured(): Boolean {
        return clientSubUrl.isNotBlank()
    }
}
