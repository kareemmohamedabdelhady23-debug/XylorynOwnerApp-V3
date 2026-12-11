package com.xyloryn.owner.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.xyloryn.owner.R
import com.xyloryn.owner.ui.components.XylorynEmblem
import com.xyloryn.owner.ui.theme.BloodRed
import com.xyloryn.owner.ui.theme.CarbonBlack
import com.xyloryn.owner.ui.theme.ObsidianBlack
import com.xyloryn.owner.ui.theme.SubtleBorder
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite

/**
 * Official Android BiometricPrompt Lock Screen.
 * Never stores biometric data and never auto-bypasses authentication.
 */
@Composable
fun BiometricLockScreen(
    errorMessage: String?,
    onAuthSucceeded: () -> Unit,
    onAuthError: (String) -> Unit
) {
    val context = LocalContext.current
    val promptTitle = stringResource(R.string.biometric_title)
    val promptSubtitle = stringResource(R.string.biometric_subtitle)
    val errFailed = stringResource(R.string.biometric_err_failed)
    val errCanceled = stringResource(R.string.biometric_err_canceled)
    val errUnavailable = stringResource(R.string.biometric_err_unavailable)

    val launchPrompt: () -> Unit = {
        val activity = context as? FragmentActivity
        if (activity == null) {
            onAuthError(errUnavailable)
        } else {
            val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL

            val manager = BiometricManager.from(activity)
            val canAuth = manager.canAuthenticate(authenticators)

            if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
                onAuthError(errUnavailable)
            } else {
                val executor = ContextCompat.getMainExecutor(activity)
                val callback = object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        onAuthSucceeded()
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        onAuthError(errFailed)
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        val msg = if (errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                            errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                            errorCode == BiometricPrompt.ERROR_CANCELED
                        ) {
                            errCanceled
                        } else {
                            errString.toString()
                        }
                        onAuthError(msg)
                    }
                }

                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle(promptTitle)
                    .setSubtitle(promptSubtitle)
                    .setAllowedAuthenticators(authenticators)
                    .build()

                BiometricPrompt(activity, executor, callback).authenticate(promptInfo)
            }
        }
    }

    LaunchedEffect(Unit) {
        launchPrompt()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(CarbonBlack)
                .border(1.dp, SubtleBorder, RoundedCornerShape(28.dp))
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            XylorynEmblem(size = 74.dp, redIllumination = 0.45f)

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.brand_name),
                color = TitaniumWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 6.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.vehicle_model),
                style = MaterialTheme.typography.labelSmall,
                color = TitaniumSilver,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(26.dp))

            Icon(
                imageVector = Icons.Rounded.Fingerprint,
                contentDescription = null,
                tint = BloodRed,
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.biometric_locked_title),
                style = MaterialTheme.typography.titleMedium,
                color = TitaniumWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = errorMessage ?: stringResource(R.string.biometric_locked_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = if (errorMessage != null) BloodRed else TitaniumSilver,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = launchPrompt,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BloodRed,
                    contentColor = TitaniumWhite
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(
                        if (errorMessage != null) R.string.biometric_retry_btn else R.string.biometric_unlock_btn
                    ),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}
