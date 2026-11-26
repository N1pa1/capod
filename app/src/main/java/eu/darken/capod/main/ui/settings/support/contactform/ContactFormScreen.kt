package eu.darken.capod.main.ui.settings.support.contactform

import android.content.ActivityNotFoundException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.ArrowBack
import androidx.compose.material.icons.twotone.Email
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.darken.capod.R
import eu.darken.capod.common.compose.ConfirmationDialog
import eu.darken.capod.common.error.ErrorEventHandler
import eu.darken.capod.common.navigation.NavigationEventHandler
import eu.darken.capod.main.ui.settings.support.contactform.ContactFormViewModel.Category

@Composable
fun ContactFormScreenHost(vm: ContactFormViewModel = hiltViewModel()) {
    ErrorEventHandler(vm)
    NavigationEventHandler(vm)

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var hasSentEmail by remember { mutableStateOf(false) }
    var showSentConfirm by remember { mutableStateOf(false) }

    LifecycleResumeEffect(hasSentEmail) {
        if (hasSentEmail) {
            showSentConfirm = true
            hasSentEmail = false
        }
        onPauseOrDispose {}
    }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is ContactFormViewModel.Event.OpenEmail -> try {
                    hasSentEmail = true
                    context.startActivity(event.intent)
                } catch (e: ActivityNotFoundException) {
                    hasSentEmail = false
                    snackbarHostState.showSnackbar(context.getString(R.string.support_contact_no_email_app))
                }
            }
        }
    }

    if (showSentConfirm) {
        ConfirmationDialog(
            title = stringResource(R.string.support_contact_sent_title),
            message = stringResource(R.string.support_contact_sent_message),
            confirmLabel = stringResource(R.string.general_done_action),
            dismissLabel = stringResource(R.string.general_cancel_action),
            onConfirm = {
                showSentConfirm = false
                vm.confirmSent()
            },
            onDismiss = { showSentConfirm = false },
        )
    }

    val state by vm.state.collectAsStateWithLifecycle(initialValue = null)
    state?.let {
        ContactFormScreen(
            state = it,
            snackbarHostState = snackbarHostState,
            onNavigateUp = { vm.navUp() },
            onCategoryChange = { vm.updateCategory(it) },
            onDescriptionChange = { vm.updateDescription(it) },
            onExpectedChange = { vm.updateExpectedBehavior(it) },
            onSend = { vm.send() },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactFormScreen(
    state: ContactFormViewModel.State,
    snackbarHostState: SnackbarHostState,
    onNavigateUp: () -> Unit,
    onCategoryChange: (Category) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onExpectedChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.support_contact_label)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.TwoTone.ArrowBack,
                            contentDescription = null,
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.imePadding()) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        icon = { Icon(painterResource(R.drawable.ic_description_24), null, Modifier.size(20.dp)) },
                        title = stringResource(R.string.support_contact_category_label),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.category == Category.QUESTION,
                            onClick = { onCategoryChange(Category.QUESTION) },
                            label = { Text(stringResource(R.string.support_contact_category_question_label)) },
                        )
                        FilterChip(
                            selected = state.category == Category.FEATURE,
                            onClick = { onCategoryChange(Category.FEATURE) },
                            label = { Text(stringResource(R.string.support_contact_category_feature_label)) },
                        )
                        FilterChip(
                            selected = state.category == Category.BUG,
                            onClick = { onCategoryChange(Category.BUG) },
                            label = { Text(stringResource(R.string.support_contact_category_bug_label)) },
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = state.description,
                        onValueChange = onDescriptionChange,
                        label = { Text(stringResource(R.string.support_contact_description_label)) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    WordCountText(current = state.descriptionWords, minimum = 20)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when (state.category) {
                            Category.BUG -> stringResource(R.string.support_contact_description_bug_hint)
                            Category.FEATURE -> stringResource(R.string.support_contact_description_feature_hint)
                            Category.QUESTION -> stringResource(R.string.support_contact_description_question_hint)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.isBug) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = state.expectedBehavior,
                            onValueChange = onExpectedChange,
                            label = { Text(stringResource(R.string.support_contact_expected_label)) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        WordCountText(current = state.expectedWords, minimum = 10)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.support_contact_expected_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Icon(
                        painterResource(R.drawable.ic_contact_support_24),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.support_contact_welcome),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Button(
                onClick = onSend,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canSend,
            ) {
                if (state.isSending) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.TwoTone.Email, null, Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.support_contact_send_action))
            }

            Text(
                text = stringResource(R.string.support_contact_footer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionHeader(icon: @Composable () -> Unit, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        icon()
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun WordCountText(current: Int, minimum: Int) {
    val color = when {
        current == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
        current < minimum -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }
    Text(
        text = pluralStringResource(R.plurals.support_contact_word_count, current, current, minimum),
        style = MaterialTheme.typography.bodySmall,
        color = color,
    )
}
