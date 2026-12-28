package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.ChallengeDataCard
import com.example.ui.components.HeaderBar
import com.example.ui.components.OfflineSecurityPill
import com.example.ui.components.SecretCard
import com.example.ui.components.SecurityInfoDialog
import com.example.ui.components.SignatureResultCard

@Composable
fun MainScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scrollState = rememberScrollState()

  val feedbackMessage = uiState.feedbackEvent?.let { event ->
    val resId = when (event) {
      FeedbackEvent.CLIPBOARD_EMPTY -> R.string.clipboard_empty_message
      FeedbackEvent.PARSED_SUCCESS -> R.string.parsed_success_message
      FeedbackEvent.SIGNATURE_COPIED -> R.string.action_signature_copied
      FeedbackEvent.CLEARED -> R.string.cleared_message
      FeedbackEvent.GENERATION_ERROR -> R.string.err_generate_failed
    }
    stringResource(resId)
  }

  LaunchedEffect(uiState.feedbackToken, feedbackMessage) {
    if (feedbackMessage != null && uiState.feedbackEvent != null) {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message = feedbackMessage)
      viewModel.onFeedbackConsumed()
    }
  }

  if (uiState.showSecurityDialog) {
    SecurityInfoDialog(onDismiss = { viewModel.onShowSecurityDialog(false) })
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .imePadding(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 520.dp)
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          HeaderBar(
            onSecurityInfoClick = { viewModel.onShowSecurityDialog(true) },
          )
          OfflineSecurityPill(
            modifier = Modifier.padding(start = 4.dp),
          )
        }

        SecretCard(
          secret = uiState.secret,
          isSecretVisible = uiState.isSecretVisible,
          onSecretChange = viewModel::onSecretChange,
          onToggleVisibility = viewModel::onToggleSecretVisibility,
        )

        ChallengeDataCard(
          rawInput = uiState.rawChallengeInput,
          parseResult = uiState.parseResult,
          onRawInputChange = viewModel::onChallengeInputChange,
          onPasteAndParseClick = {
            focusManager.clearFocus()
            val text = readPlainTextFromClipboard(context)
            viewModel.onPasteAndParse(text)
          },
        )

        Button(
          onClick = {
            focusManager.clearFocus()
            viewModel.onGenerateSignature()
          },
          enabled = uiState.canGenerate,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("generate_signature_button"),
          shape = MaterialTheme.shapes.medium,
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
          ),
        ) {
          Icon(
            imageVector = Icons.Outlined.VpnKey,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_generate_signature),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        SignatureResultCard(
          signature = uiState.signature,
          onCopyClick = {
            val sig = uiState.signature
            if (!sig.isNullOrEmpty()) {
              copyExactSignatureToClipboard(context, sig)
              viewModel.onSignatureCopied()
            }
          },
        )

        Button(
          onClick = {
            focusManager.clearFocus()
            viewModel.onClearAll()
          },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("clear_all_button"),
          shape = MaterialTheme.shapes.medium,
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary,
          ),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteSweep,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_clear_all),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 36.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = stringResource(R.string.footer_primary),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = stringResource(R.string.footer_secondary),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

private fun readPlainTextFromClipboard(context: Context): String? {
  val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return null
  val clipData = clipboard.primaryClip ?: return null
  if (clipData.itemCount <= 0) return null
  return clipData.getItemAt(0).coerceToText(context)?.toString()
}

private fun copyExactSignatureToClipboard(context: Context, signature: String) {
  val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
  val clip = ClipData.newPlainText("HMAC-SHA256 Signature", signature)
  clipboard.setPrimaryClip(clip)
}
