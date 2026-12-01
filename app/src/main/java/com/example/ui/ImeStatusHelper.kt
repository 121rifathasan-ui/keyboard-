package com.example.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import com.example.ime.LipiInputMethodService

data class ImeActivationStatus(
    val isEnabled: Boolean = false,
    val isSelected: Boolean = false,
) {
    val isFullyReady: Boolean get() = isEnabled && isSelected
}

object ImeStatusHelper {

    fun checkStatus(context: Context): ImeActivationStatus {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return ImeActivationStatus()

        val expectedComponent = ComponentName(context, LipiInputMethodService::class.java)
        val enabledList = imm.enabledInputMethodList
        val isEnabled = enabledList.any { info ->
            info.packageName == context.packageName ||
                info.component == expectedComponent
        }

        val currentDefault = try {
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.DEFAULT_INPUT_METHOD,
            )
        } catch (_: SecurityException) {
            null
        }

        val expectedShort = expectedComponent.flattenToShortString()
        val expectedFull = expectedComponent.flattenToString()
        val isSelected = currentDefault != null && (
            currentDefault == expectedShort ||
                currentDefault == expectedFull ||
                currentDefault.startsWith("${context.packageName}/")
            )

        return ImeActivationStatus(
            isEnabled = isEnabled,
            isSelected = isSelected,
        )
    }

    fun openInputMethodSettings(context: Context) {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun showInputMethodPicker(context: Context) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
    }
}
