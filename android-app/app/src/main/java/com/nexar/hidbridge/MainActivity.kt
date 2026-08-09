package com.nexar.hidbridge

import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexar.hidbridge.ui.NexarApp
import com.nexar.hidbridge.ui.NexarTheme
import com.nexar.hidbridge.ui.NexarViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: NexarViewModel by viewModels {
        NexarViewModel.factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestModernBluetoothPermissions()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            NexarTheme {
                NexarApp(
                    state = state,
                    onNavigate = viewModel::navigate,
                    onKeyEvent = viewModel::handleKeyEvent,
                    onMotionEvent = viewModel::handleMotionEvent,
                    onRequestUsbPermission = viewModel::requestUsbPermission,
                    onSelectProfile = viewModel::selectProfile,
                    onSaveMapping = viewModel::saveMapping,
                    onRestoreMapping = viewModel::restoreMapping,
                    onCreateProfile = viewModel::createProfile,
                    onDeleteProfile = viewModel::deleteProfile,
                    onCalibrate = viewModel::calibrate,
                    onUpdateCalibration = viewModel::updateCalibration,
                    onClearLog = viewModel::clearLog,
                )
            }
        }
    }

    private fun requestModernBluetoothPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val missing = arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
            ).filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
            if (missing.isNotEmpty()) {
                ActivityCompat.requestPermissions(this, missing.toTypedArray(), 4101)
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        viewModel.handleKeyEvent(event)
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        viewModel.handleMotionEvent(event)
        return super.dispatchGenericMotionEvent(event)
    }
}