package com.longge.wol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import com.longge.wol.ui.WolScreen
import com.longge.wol.ui.WolTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels { AppViewModel.factory(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dark = isSystemInDarkTheme()
            // 状态栏 / 导航栏图标颜色随明暗主题切换
            LaunchedEffect(dark) {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            val state by viewModel.state.collectAsState()
            WolTheme(darkTheme = dark) {
                WolScreen(
                    state = state,
                    onModeChange = viewModel::onModeChange,
                    onLanIpChange = viewModel::onLanIpChange,
                    onLanMacChange = viewModel::onLanMacChange,
                    onWanHostChange = viewModel::onWanHostChange,
                    onWanPortChange = viewModel::onWanPortChange,
                    onWanIpChange = viewModel::onWanIpChange,
                    onWanMacChange = viewModel::onWanMacChange,
                    onSend = viewModel::sendForm,
                    onWakeProfile = viewModel::wakeProfile,
                    onLoadProfile = viewModel::loadProfile,
                    onRequestDelete = viewModel::requestDelete,
                    onCancelDelete = viewModel::cancelDelete,
                    onConfirmDelete = viewModel::confirmDelete,
                    onDismissStatus = viewModel::dismissStatus,
                )
            }
        }
    }
}
