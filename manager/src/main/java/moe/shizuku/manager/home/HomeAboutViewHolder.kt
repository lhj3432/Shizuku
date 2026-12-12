package moe.shizuku.manager.home

import android.content.Intent
import android.os.Process
import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import moe.shizuku.manager.R
import moe.shizuku.manager.databinding.HomeAboutBinding
import moe.shizuku.manager.ktx.toHtml
import moe.shizuku.manager.settings.SettingsActivity
import moe.shizuku.manager.utils.AppIconCache
import rikka.recyclerview.BaseViewHolder
import rikka.recyclerview.BaseViewHolder.Creator

class HomeAboutViewHolder(private val binding: HomeAboutBinding, root: View) :
    BaseViewHolder<Any?>(root) {

    companion object {
        val CREATOR = Creator<Any> { inflater: LayoutInflater, parent: ViewGroup? ->
            val binding = HomeAboutBinding.inflate(inflater, parent, false)
            HomeAboutViewHolder(binding, binding.root)
        }
    }

    init {
        val context = binding.root.context

        binding.icon.setImageBitmap(
            AppIconCache.getOrLoadBitmap(
                context,
                context.applicationInfo,
                Process.myUid() / 100000,
                context.resources.getDimensionPixelOffset(R.dimen.default_app_icon_size)
            )
        )

        binding.versionName.text = context.packageManager
            .getPackageInfo(context.packageName, 0).versionName

        binding.sourceCode.movementMethod = LinkMovementMethod.getInstance()
        binding.sourceCode.text = context.getString(
            R.string.about_view_source_code,
            "<b><a href=\"https://github.com/lhj1618GitHub/Shizuku\">GitHub</a></b>"
        ).toHtml()

        binding.settingsEntry.setOnClickListener {
            context.startActivity(Intent(context, SettingsActivity::class.java))
        }
    }
}