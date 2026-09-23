package com.pemmob.saskia.ui.screen

import android.net.Uri

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.pemmob.saskia.R
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubungiKamiScreen(
    navController: NavController?
) {

    var emailText by remember {
        mutableStateOf("")
    }

    var messageText by remember {
        mutableStateOf("")
    }

    var problemType by rememberSaveable {
        mutableStateOf("Pilih Tipe Pesan")
    }

    var isAgreed by rememberSaveable {
        mutableStateOf(false)
    }

    var imageUri by remember {
        mutableStateOf<Uri?>(null)
    }

    val isEmailValid =
        emailText.contains("@") &&
                emailText.isNotBlank()

    val isMessageValid =
        messageText.length >= 10

    val isFormValid =
        isEmailValid &&
                isMessageValid &&
                isAgreed &&
                problemType != "Pilih Tipe Pesan"

    val scope = rememberCoroutineScope()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },
        topBar = {
            TopAppBar(
                title = {
                    Text("Hubungi Kami")
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController?.popBackStack()
                        }
                    ) {
                        Icon(
                            painter = painterResource(
                                id = R.drawable.back_icon
                            ),
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor =
                        MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->

        StatelessFormHubungiKami(
            modifier = Modifier.padding(paddingValues),

            email = emailText,

            onEmailChange = {
                emailText = it
            },

            isEmailValid = isEmailValid,

            message = messageText,

            onMessageChange = {
                messageText = it
            },

            isMessageValid = isMessageValid,

            problemType = problemType,

            onProblemTypeChange = {
                problemType = it
            },

            isAgreed = isAgreed,

            onAgreedChange = {
                isAgreed = it
            },

            imageUri = imageUri,

            onImagePicked = {
                imageUri = it
            },

            isFormValid = isFormValid,

            onSubmit = {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "Pesan Terkirim!"
                    )
                }
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatelessFormHubungiKami(
    modifier: Modifier = Modifier,
    email: String,
    onEmailChange: (String) -> Unit,
    isEmailValid: Boolean,
    message: String,
    onMessageChange: (String) -> Unit,
    isMessageValid: Boolean,
    problemType: String,
    onProblemTypeChange: (String) -> Unit,
    isAgreed: Boolean,
    onAgreedChange: (Boolean) -> Unit,
    imageUri: Uri?,
    onImagePicked: (Uri?) -> Unit,
    isFormValid: Boolean,
    onSubmit: () -> Unit
) {

    val photoPickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia(),
            onResult = { uri ->
                onImagePicked(uri)
            }
        )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(all = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Hubungi Kami",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(
                Alignment.Start
            )
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // EMAIL

        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = {
                Text("Email Anda")
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(
                        id = R.drawable.mail_icon
                    ),
                    contentDescription = "Email"
                )
            },
            isError = email.isNotEmpty() &&
                    !isEmailValid,
            supportingText = {
                if (
                    email.isNotEmpty() &&
                    !isEmailValid
                ) {
                    Text("Format Email Salah")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // DROPDOWN TIPE PESAN

        // DROPDOWN TIPE PESAN

        var expanded by remember {
            mutableStateOf(false)
        }

        val options = listOf(
            "Pertanyaan",
            "Keluhan",
            "Saran"
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {
                expanded = !expanded
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedTextField(
                value = problemType,
                onValueChange = {},
                readOnly = true,
                label = {
                    Text("Tipe Pesan")
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = expanded
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                colors = ExposedDropdownMenuDefaults
                    .outlinedTextFieldColors()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {

                options.forEach { selectionOption ->

                    DropdownMenuItem(
                        text = {
                            Text(selectionOption)
                        },
                        onClick = {
                            onProblemTypeChange(
                                selectionOption
                            )

                            expanded = false
                        }
                    )
                }
            }
        }
        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // PESAN

        OutlinedTextField(
            value = message,
            onValueChange = onMessageChange,
            label = {
                Text("Pesan")
            },
            isError = message.isNotEmpty() &&
                    !isMessageValid,
            supportingText = {
                if (
                    message.isNotEmpty() &&
                    !isMessageValid
                ) {
                    Text(
                        "Pesan minimal 10 karakter"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            shape = MaterialTheme.shapes.medium
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // UNGGAH BUKTI

        OutlinedButton(
            onClick = {

                photoPickerLauncher.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts
                            .PickVisualMedia
                            .ImageOnly
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = MaterialTheme.shapes.large
        ) {

            Icon(
                painter = painterResource(
                    id = R.drawable.check_icon
                ),
                contentDescription = "Upload"
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                "Unggah Bukti (Screenshot / Foto)"
            )
        }

        // FILE YANG DIPILIH

        if (imageUri != null) {

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme
                            .surfaceVariant
                )
            ) {

                Row(
                    modifier = Modifier.padding(
                        all = 12.dp
                    ),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        painter = painterResource(
                            id = R.drawable.info_icon
                        ),
                        contentDescription = "File"
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        "File terpilih: " +
                                "${imageUri.lastPathSegment}"
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // CHECKBOX

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Checkbox(
                checked = isAgreed,
                onCheckedChange =
                    onAgreedChange
            )

            Text(
                "Saya menyetujui syarat & ketentuan"
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // KIRIM PESAN

        Button(
            onClick = onSubmit,
            enabled = isFormValid,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.Center
            ) {

                Icon(
                    painter = painterResource(
                        id = R.drawable.send_icon
                    ),
                    contentDescription = "Send"
                )

                Spacer(
                    modifier = Modifier.width(4.dp)
                )

                Text(
                    "Kirim Pesan",
                    style =
                        MaterialTheme.typography
                            .labelLarge
                )
            }
        }
    }
}