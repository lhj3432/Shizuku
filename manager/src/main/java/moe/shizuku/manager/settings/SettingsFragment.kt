package moe.shizuku.manager.settings

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.*
import androidx.recyclerview.widget.RecyclerView
import moe.shizuku.manager.R
import moe.shizuku.manager.ShizukuSettings
import moe.shizuku.manager.app.ThemeHelper
import moe.shizuku.manager.app.ThemeHelper.KEY_USE_SYSTEM_COLOR
import rikka.recyclerview.addEdgeSpacing
import rikka.recyclerview.fixEdgeEffect
import rikka.widget.borderview.BorderRecyclerView
import moe.shizuku.manager.ShizukuSettings.NIGHT_MODE as KEY_NIGHT_MODE

class SettingsFragment : PreferenceFragmentCompat() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        preferenceManager.setStorageDeviceProtected()
        preferenceManager.sharedPreferencesName = ShizukuSettings.NAME
        preferenceManager.sharedPreferencesMode = Context.MODE_PRIVATE
        setPreferencesFromResource(R.xml.settings, null)

        val nightModePreference = findPreference<ListPreference>(KEY_NIGHT_MODE)
        val useSystemColorPreference = findPreference<TwoStatePreference>(KEY_USE_SYSTEM_COLOR)

        if (nightModePreference != null) {
            // 夜间模式以 int 形式保存在 ShizukuSettings 中，这里不使用 Preference 自带的持久化
            nightModePreference.isPersistent = false
            nightModePreference.value = ShizukuSettings.getNightMode().toString()
            nightModePreference.onPreferenceChangeListener =
                Preference.OnPreferenceChangeListener { _, newValue: Any? ->
                    val value = (newValue as? String)?.toIntOrNull() ?: return@OnPreferenceChangeListener false
                    if (ShizukuSettings.getNightMode() != value) {
                        ShizukuSettings.setNightMode(value)
                        AppCompatDelegate.setDefaultNightMode(value)
                        activity?.recreate()
                    }
                    true
                }
        }

        if (useSystemColorPreference != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                useSystemColorPreference.onPreferenceChangeListener =
                    Preference.OnPreferenceChangeListener { _: Preference?, value: Any? ->
                        if (value is Boolean) {
                            if (ThemeHelper.isUsingSystemColor() != value) {
                                activity?.recreate()
                            }
                        }
                        true
                    }
            } else {
                useSystemColorPreference.isVisible = false
            }
        }
    }

    override fun onCreateRecyclerView(
        inflater: LayoutInflater,
        parent: ViewGroup,
        savedInstanceState: Bundle?
    ): RecyclerView {
        val recyclerView = super.onCreateRecyclerView(inflater, parent, savedInstanceState)
        if (recyclerView is BorderRecyclerView) {
            recyclerView.fixEdgeEffect()
        }
        recyclerView.addEdgeSpacing(bottom = 8f, unit = TypedValue.COMPLEX_UNIT_DIP)

        val lp = recyclerView.layoutParams
        if (lp is FrameLayout.LayoutParams) {
            lp.rightMargin = recyclerView.context.resources.getDimension(R.dimen.rd_activity_horizontal_margin).toInt()
            lp.leftMargin = lp.rightMargin
        }

        return recyclerView
    }
}