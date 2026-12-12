package moe.shizuku.manager.starter

import moe.shizuku.manager.application
import java.io.File

object Starter {

    private val starterFile = File(application.applicationInfo.nativeLibraryDir, "libshizuku.so")

    private val userCommand: String = starterFile.absolutePath

    val internalCommand = "$userCommand --apk=${application.applicationInfo.sourceDir}"
}