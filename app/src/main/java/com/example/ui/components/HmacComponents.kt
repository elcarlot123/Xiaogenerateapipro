package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.crypto.ChallengeParseResult
import com.example.crypto.FieldValidation
import com.example.crypto.ValidationError
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoResultStyle
import com.example.ui.theme.XiaoThemeExtras

@Composable
fun HeaderBar(
  onSecurityInfoClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 4.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(13.dp),
  ) {
    Box(
      modifier = Modifier
        .size(46.dp)
        .clip(RoundedCornerShape(15.dp))
        .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Outlined.Shield,
        contentDescription = stringResource(R.string.app_logo_description),
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(24.dp),
      )
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(1.dp))
      Text(
        text = stringResource(R.string.app_subtitle),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    IconButton(
      onClick = onSecurityInfoClick,
      modifier = Modifier.testTag("security_info_button"),
    ) {
      Icon(
        imageVector = Icons.Outlined.Info,
        contentDescription = stringResource(R.string.action_security_info),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
fun OfflineSecurityPill(modifier: Modifier = Modifier) {
  val statusColors = XiaoThemeExtras.statusColors
  Surface(
    modifier = modifier.testTag("offline_security_badge"),
    shape = RoundedCornerShape(999.dp),
    color = statusColors.successContainer,
    border = BorderStroke(1.dp, statusColors.success.copy(alpha = 0.25f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.Lock,
        contentDescription = null,
        tint = statusColors.success,
        modifier = Modifier.size(13.dp),
      )
      Text(
        text = stringResource(R.string.local_only_badge),
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.6.sp,
        ),
        color = statusColors.success,
      )
    }
  }
}

@Composable
fun SectionCard(
  title: String,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shadowElevation = 1.dp,
    tonalElevation = 0.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(13.dp))
      content()
    }
  }
}

@Composable
fun SecretCard(
  secret: String,
  isSecretVisible: Boolean,
  onSecretChange: (String) -> Unit,
  onToggleVisibility: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val fieldColors = outlinedFieldColors()
  val toggleDesc = stringResource(
    if (isSecretVisible) R.string.action_hide_secret else R.string.action_show_secret
  )

  SectionCard(
    title = stringResource(R.string.section_secret_title),
    modifier = modifier.testTag("secret_card"),
  ) {
    Text(
      text = stringResource(R.string.label_secret),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(7.dp))
    OutlinedTextField(
      value = secret,
      onValueChange = onSecretChange,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("secret_input"),
      placeholder = {
        Text(
          text = stringResource(R.string.placeholder_secret),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
        )
      },
      singleLine = true,
      textStyle = if (isSecretVisible) {
        MonoCodeStyle.copy(color = MaterialTheme.colorScheme.onSurface)
      } else {
        MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface)
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Outlined.Key,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(19.dp),
        )
      },
      trailingIcon = {
        IconButton(
          onClick = onToggleVisibility,
          modifier = Modifier
            .testTag("toggle_secret_visibility_button")
            .semantics { contentDescription = toggleDesc },
        ) {
          Icon(
            imageVector = if (isSecretVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
      },
      visualTransformation = if (isSecretVisible) {
        VisualTransformation.None
      } else {
        PasswordVisualTransformation()
      },
      keyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Password,
        autoCorrectEnabled = false,
        imeAction = ImeAction.Next,
      ),
      shape = RoundedCornerShape(13.dp),
      colors = fieldColors,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.helper_secret),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
fun ChallengeDataCard(
  rawInput: String,
  parseResult: ChallengeParseResult,
  onRawInputChange: (String) -> Unit,
  onPasteAndParseClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val fieldColors = outlinedFieldColors()
  val statusColors = XiaoThemeExtras.statusColors

  SectionCard(
    title = stringResource(R.string.section_challenge_title),
    modifier = modifier.testTag("challenge_card"),
  ) {
    Text(
      text = stringResource(R.string.label_challenge_input),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(7.dp))
    OutlinedTextField(
      value = rawInput,
      onValueChange = onRawInputChange,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 104.dp)
        .testTag("challenge_input"),
      placeholder = {
        Text(
          text = stringResource(R.string.placeholder_challenge_input),
          style = MonoCodeStyle,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
        )
      },
      textStyle = MonoCodeStyle.copy(color = MaterialTheme.colorScheme.onSurface),
      isError = parseResult.generalError != null,
      keyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Ascii,
        autoCorrectEnabled = false,
      ),
      maxLines = 8,
      minLines = 3,
      shape = RoundedCornerShape(13.dp),
      colors = fieldColors,
    )

    Spacer(modifier = Modifier.height(11.dp))

    Button(
      onClick = onPasteAndParseClick,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .testTag("paste_parse_button"),
      shape = MaterialTheme.shapes.medium,
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.primary,
      ),
      elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.ContentPaste,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.action_paste_parse),
        style = MaterialTheme.typography.labelLarge,
      )
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.helper_challenge_input),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    AnimatedVisibility(
      visible = parseResult.generalError != null,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      val errorRes = parseResult.generalError?.let(::errorStringRes)
      if (errorRes != null) {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .testTag("parse_error_banner"),
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.errorContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.ErrorOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(errorRes),
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Spacer(modifier = Modifier.height(10.dp))

    ValidationStatusRow(
      label = stringResource(R.string.label_status_challenge),
      validation = parseResult.challengeValidation,
      modifier = Modifier.testTag("status_challenge_row"),
    )
    ValidationStatusRow(
      label = stringResource(R.string.label_status_nonce),
      validation = parseResult.nonceValidation,
      modifier = Modifier.testTag("status_nonce_row"),
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 6.dp)
        .testTag("status_format_row"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.label_status_format),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = stringResource(
          if (parseResult.isReady) R.string.status_ready else R.string.status_not_ready
        ),
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
        color = if (parseResult.isReady) {
          statusColors.success
        } else {
          MaterialTheme.colorScheme.onSurface
        },
      )
    }

    AnimatedVisibility(
      visible = parseResult.isReady,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 10.dp)
          .testTag("parsed_summary_container"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ReadOnlyHexSummary(
          label = stringResource(R.string.label_parsed_challenge),
          value = parseResult.challengeHex,
          tag = "parsed_challenge_value",
        )
        ReadOnlyHexSummary(
          label = stringResource(R.string.label_parsed_nonce),
          value = parseResult.nonceHex,
          tag = "parsed_nonce_value",
        )
      }
    }
  }
}

@Composable
private fun ValidationStatusRow(
  label: String,
  validation: FieldValidation,
  modifier: Modifier = Modifier,
) {
  val statusColors = XiaoThemeExtras.statusColors
  val (text, color, icon) = when (validation) {
    FieldValidation.Waiting -> Triple(
      stringResource(R.string.status_waiting),
      MaterialTheme.colorScheme.onSurfaceVariant,
      Icons.Outlined.Schedule,
    )
    FieldValidation.Valid -> Triple(
      stringResource(R.string.status_valid),
      statusColors.success,
      Icons.Outlined.CheckCircle,
    )
    is FieldValidation.Invalid -> Triple(
      stringResource(errorStringRes(validation.error)),
      MaterialTheme.colorScheme.error,
      Icons.Outlined.ErrorOutline,
    )
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp),
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(end = 10.dp),
    )
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.weight(1f, fill = false),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
        color = color,
        textAlign = TextAlign.End,
      )
    }
  }
}

@Composable
private fun ReadOnlyHexSummary(
  label: String,
  value: String,
  tag: String,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.small)
      .background(MaterialTheme.colorScheme.background)
      .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
      .padding(horizontal = 12.dp, vertical = 9.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
      ),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(3.dp))
    Text(
      text = value,
      style = MonoCodeStyle.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.testTag(tag),
    )
  }
}

@Composable
fun SignatureResultCard(
  signature: String?,
  onCopyClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val hasSignature = !signature.isNullOrEmpty()
  SectionCard(
    title = stringResource(R.string.section_result_title),
    modifier = modifier.testTag("result_card"),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.small)
        .background(MaterialTheme.colorScheme.background)
        .border(
          width = 1.dp,
          color = if (hasSignature) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
          } else {
            MaterialTheme.colorScheme.outline
          },
          shape = MaterialTheme.shapes.small,
        )
        .padding(14.dp),
    ) {
      if (hasSignature) {
        SelectionContainer {
          Text(
            text = signature,
            style = MonoResultStyle,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("signature_output_text"),
          )
        }
      } else {
        Text(
          text = stringResource(R.string.placeholder_signature),
          style = MonoCodeStyle,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
          modifier = Modifier.testTag("signature_placeholder_text"),
        )
      }
    }

    if (hasSignature) {
      Spacer(modifier = Modifier.height(7.dp))
      Text(
        text = stringResource(R.string.label_signature_meta),
        style = MaterialTheme.typography.labelSmall,
        color = XiaoThemeExtras.statusColors.success,
      )
    }

    Spacer(modifier = Modifier.height(11.dp))

    Button(
      onClick = onCopyClick,
      enabled = hasSignature,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .testTag("copy_signature_button"),
      shape = MaterialTheme.shapes.medium,
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.primary,
        disabledContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        disabledContentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
      ),
      elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.ContentCopy,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.action_copy_signature),
        style = MaterialTheme.typography.labelLarge,
      )
    }

    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = stringResource(R.string.result_disclaimer),
      style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
fun SecurityInfoDialog(
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Outlined.Shield,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = {
      Text(
        text = stringResource(R.string.dialog_security_title),
        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
      )
    },
    text = {
      Text(
        text = stringResource(R.string.dialog_security_body),
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("security_dialog_close_button"),
      ) {
        Text(text = stringResource(R.string.action_close))
      }
    },
    containerColor = MaterialTheme.colorScheme.surface,
    shape = MaterialTheme.shapes.large,
  )
}

@Composable
private fun outlinedFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedBorderColor = MaterialTheme.colorScheme.primary,
  unfocusedBorderColor = MaterialTheme.colorScheme.outline,
  errorBorderColor = MaterialTheme.colorScheme.error,
  focusedContainerColor = MaterialTheme.colorScheme.surface,
  unfocusedContainerColor = MaterialTheme.colorScheme.surface,
  errorContainerColor = MaterialTheme.colorScheme.surface,
  cursorColor = MaterialTheme.colorScheme.primary,
)

private fun errorStringRes(error: ValidationError): Int = when (error) {
  ValidationError.EMPTY_INPUT -> R.string.err_empty_input
  ValidationError.INVALID_LINE_FORMAT -> R.string.err_invalid_line
  ValidationError.UNKNOWN_KEY -> R.string.err_unknown_key
  ValidationError.DUPLICATE_KEY -> R.string.err_duplicate_key
  ValidationError.MISSING_CHALLENGE -> R.string.err_missing_challenge
  ValidationError.MISSING_NONCE -> R.string.err_missing_nonce
  ValidationError.CHALLENGE_NON_HEX -> R.string.err_challenge_non_hex
  ValidationError.CHALLENGE_INVALID_LENGTH -> R.string.err_challenge_length
  ValidationError.NONCE_NON_HEX -> R.string.err_nonce_non_hex
  ValidationError.NONCE_INVALID_LENGTH -> R.string.err_nonce_length
  ValidationError.SECRET_EMPTY -> R.string.err_secret_invalid
  ValidationError.GENERATION_FAILED -> R.string.err_generate_failed
}
