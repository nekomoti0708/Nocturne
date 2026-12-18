package com.example.nocturne

import androidx.compose.runtime.Composable

/**
 * commonMainからTermuxコマンドを実行するためのインターフェース
 */
interface TermuxLauncher {
    fun runCommand(
        commandPath: String = "/data/data/com.termux/files/usr/bin/bash",
        arguments: Array<String> = emptyArray(),
        workDir: String = "/data/data/com.termux/files/home",
        inBackground: Boolean = false
    )

    fun runBashCommand(
        command: String,
        workDir: String = "/data/data/com.termux/files/home",
        inBackground: Boolean = false
    )
}

/**
 * Compose UIからTermuxLauncherを取得するためのComposable関数
 */
@Composable
expect fun rememberTermuxLauncher(): TermuxLauncher
