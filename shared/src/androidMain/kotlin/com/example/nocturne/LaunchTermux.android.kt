package com.example.nocturne

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

class AndroidTermuxLauncher(private val context: Context) : TermuxLauncher {

    companion object {
        private const val TAG = "TermuxLauncher"
        private const val PERMISSION_RUN_COMMAND = "com.termux.permission.RUN_COMMAND"

        // Termux 公式 RUN_COMMAND インテントのエクストラキー
        private const val EXTRA_RUN_COMMAND_PATH = "com.termux.RUN_COMMAND_PATH"
        private const val EXTRA_RUN_COMMAND_ARGUMENTS = "com.termux.RUN_COMMAND_ARGUMENTS"
        private const val EXTRA_RUN_COMMAND_WORKDIR = "com.termux.RUN_COMMAND_WORKDIR"
        private const val EXTRA_RUN_COMMAND_BACKGROUND = "com.termux.RUN_COMMAND_BACKGROUND"
        private const val EXTRA_RUN_COMMAND_SESSION_ACTION = "com.termux.RUN_COMMAND_SESSION_ACTION"
    }

    override fun runCommand(
        commandPath: String,
        arguments: Array<String>,
        workDir: String,
        inBackground: Boolean
    ) {
        // 1. Termux アプリがインストールされているか確認
        if (!isTermuxInstalled()) {
            val msg = "Termux アプリがインストールされていません。"
            Log.e(TAG, msg)
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            return
        }

        // 2. RUN_COMMAND パーミッションの確認とリクエスト
        if (context.checkSelfPermission(PERMISSION_RUN_COMMAND) != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "RUN_COMMAND パーミッションが未許可です。リクエストを実行します。")
            (context as? Activity)?.requestPermissions(
                arrayOf(PERMISSION_RUN_COMMAND),
                1000
            )
            Toast.makeText(context, "Termuxの実行権限を許可してください。", Toast.LENGTH_SHORT).show()
        }

        // 3. RUN_COMMAND インテントの構築 (Termux 公式の正しいキー名を使用)
        val intent = Intent().apply {
            setClassName("com.termux", "com.termux.app.RunCommandService")
            action = "com.termux.RUN_COMMAND"
            putExtra(EXTRA_RUN_COMMAND_PATH, commandPath)
            putExtra(EXTRA_RUN_COMMAND_ARGUMENTS, arguments)
            putExtra(EXTRA_RUN_COMMAND_WORKDIR, workDir)
            putExtra(EXTRA_RUN_COMMAND_BACKGROUND, inBackground)
            putExtra(EXTRA_RUN_COMMAND_SESSION_ACTION, "0")
        }

        // 4. サービスの起動
        try {
            val component = context.startService(intent)
            if (component != null) {
                Log.d(TAG, "Termux RunCommandService 起動成功: $commandPath ${arguments.joinToString(" ")}")
            } else {
                Log.e(TAG, "Termux Service が見つからないか起動できませんでした。")
                Toast.makeText(context, "Termux サービス起動失敗。allow-external-apps 設定を確認してください。", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Termux コマンド実行中にエラーが発生しました", e)
            Toast.makeText(context, "Termux実行エラー: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    override fun runBashCommand(
        command: String,
        workDir: String,
        inBackground: Boolean
    ) {
        runCommand(
            commandPath = "/data/data/com.termux/files/usr/bin/bash",
            arguments = arrayOf("-c", command),
            workDir = workDir,
            inBackground = inBackground
        )
    }

    private fun isTermuxInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo("com.termux", 0)
            true
        } catch (_: Exception) {
            try {
                val launchIntent = context.packageManager.getLaunchIntentForPackage("com.termux")
                launchIntent != null
            } catch (_: Exception) {
                false
            }
        }
    }
}

@Composable
actual fun rememberTermuxLauncher(): TermuxLauncher {
    val context = LocalContext.current
    return remember(context) { AndroidTermuxLauncher(context) }
}
