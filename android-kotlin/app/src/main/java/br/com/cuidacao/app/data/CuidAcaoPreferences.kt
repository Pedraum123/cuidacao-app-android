package br.com.cuidacao.app.data

import android.content.Context
import br.com.cuidacao.app.model.AccountPrefs
import br.com.cuidacao.app.model.ThemeMode
import br.com.cuidacao.app.model.UserProfile

class CuidAcaoPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("cuidacao_native_prefs", Context.MODE_PRIVATE)

    fun saveUser(user: UserProfile?) {
        prefs.edit().apply {
            if (user == null) {
                remove("user_name")
                remove("user_id")
                remove("user_bairro")
            } else {
                putString("user_name", user.name)
                putString("user_id", user.identifier)
                putString("user_bairro", user.bairro)
            }
        }.apply()
    }

    fun loadUser(): UserProfile? {
        val name = prefs.getString("user_name", null) ?: return null
        val id = prefs.getString("user_id", null) ?: return null
        val bairro = prefs.getString("user_bairro", "Pitangueiras, Guarujá") ?: "Pitangueiras, Guarujá"
        return UserProfile(name, id, bairro)
    }

    fun savePrefs(p: AccountPrefs) {
        prefs.edit()
            .putString("theme_mode", p.themeMode.name)
            .putInt("font_index", p.fontIndex)
            .putBoolean("high_contrast", p.highContrast)
            .putBoolean("bold_text", p.boldText)
            .putBoolean("reading_spacing", p.readingSpacing)
            .putBoolean("large_targets", p.largeTargets)
            .putBoolean("reduce_motion", p.reduceMotion)
            .putBoolean("med_alerts", p.medAlerts)
            .putBoolean("ong_alerts", p.ongAlerts)
            .apply()
    }

    fun loadPrefs(): AccountPrefs {
        val themeStr = prefs.getString("theme_mode", ThemeMode.LIGHT.name) ?: ThemeMode.LIGHT.name
        val theme = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.LIGHT)
        return AccountPrefs(
            themeMode = theme,
            fontIndex = prefs.getInt("font_index", 1).coerceIn(0, 4),
            highContrast = prefs.getBoolean("high_contrast", false),
            boldText = prefs.getBoolean("bold_text", false),
            readingSpacing = prefs.getBoolean("reading_spacing", false),
            largeTargets = prefs.getBoolean("large_targets", false),
            reduceMotion = prefs.getBoolean("reduce_motion", false),
            medAlerts = prefs.getBoolean("med_alerts", true),
            ongAlerts = prefs.getBoolean("ong_alerts", true)
        )
    }

    fun loadFavorites(): Set<Int> {
        return prefs.getStringSet("favorite_meds", emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    fun saveFavorites(ids: Set<Int>) {
        prefs.edit().putStringSet("favorite_meds", ids.map { it.toString() }.toSet()).apply()
    }

    fun loadSubscribedAlerts(): Set<Int> {
        return prefs.getStringSet("med_alert_ids", emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    fun saveSubscribedAlerts(ids: Set<Int>) {
        prefs.edit().putStringSet("med_alert_ids", ids.map { it.toString() }.toSet()).apply()
    }
}
