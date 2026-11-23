package com.teEcclesia.identity.presentation.screen.deaconsLevelsSettings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.identity.presentation.screen.deaconsLevelsSettings.DeaconsSchoolLevelsSettingsInteractionListener
import com.teEcclesia.identity.presentation.screen.deaconsLevelsSettings.DeaconsSchoolLevelsSettingsUiState
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.add_level
import teecclesia.designsystem.generated.resources.confirm
import teecclesia.designsystem.generated.resources.edit_level
import teecclesia.designsystem.generated.resources.level_name

@Composable
fun AddEditDeaconsSchoolLevelSheet(
    state: DeaconsSchoolLevelsSettingsUiState,
    listener: DeaconsSchoolLevelsSettingsInteractionListener
) {
    BottomSheet(
        isVisible = state.isAddEditSheetOpen,
        onDismiss = listener::onDismissSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(
                    if (state.editingLevel == null) Res.string.add_level else Res.string.edit_level
                ),
                style = Theme.typography.headlineSmall,
                color = Theme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                value = state.levelNameInput,
                onValueChange = listener::onLevelNameChanged,
                labelText = stringResource(Res.string.level_name),
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (!state.isActionLoading) {
                            listener.onClickSaveLevel()
                        }
                    }
                ),
            )

            Spacer(modifier = Modifier.height(16.dp))

            AppButton(
                type = AppButtonType.Primary,
                onClick = listener::onClickSaveLevel,
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.confirm),
                state = if (state.isActionLoading) AppButtonState.Loading else AppButtonState.Enabled
            )
        }
    }
}
