package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanionSettings
import com.example.ui.companion.ChibiCompanionView
import com.example.ui.theme.DarkText
import com.example.ui.theme.SoftGreyText
import com.example.ui.theme.SoftPinkBorder
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CompanionCustomizerScreen(
    viewModel: MainViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentSettings by viewModel.settings.collectAsState()

    // Form states
    var username by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("GIRL") }
    var hairColor by remember { mutableStateOf("#FEB3C4") }
    var outfitTheme by remember { mutableStateOf("UNIFORM") }
    var testExpression by remember { mutableStateOf("happy") }

    // Initialize local values once settings load
    LaunchedEffect(currentSettings) {
        if (username.isEmpty()) {
            username = currentSettings.username
            gender = currentSettings.gender
            hairColor = currentSettings.hairColor
            outfitTheme = currentSettings.outfitTheme
        }
    }

    val hairColorOptions = listOf(
        Pair("#FEB3C4", "Pastel Pink"),
        Pair("#D1C4E9", "Lavender"),
        Pair("#B3E5FC", "Sky Blue"),
        Pair("#A8E6CF", "Mint Green"),
        Pair("#FFE0B2", "Peachy Cream"),
        Pair("#FFE082", "Anime Gold"),
        Pair("#333333", "Classic Black")
    )

    val outfitOptions = listOf(
        Pair("UNIFORM", "Sailor Uniform 🎒"),
        Pair("HOODIE", "Over Sized Hoodie 🧤"),
        Pair("CASUAL", "Cute Graphic Tee 👕"),
        Pair("MAID_BUTLER", "Maid / Butler Costume 👔")
    )

    val expressionTestOptions = listOf(
        Pair("happy", "Smile Base 😊"),
        Pair("excited", "Yay sparkle ⭐"),
        Pair("sleepy", "Zzz sleepy 💤"),
        Pair("worried", "Anxious sweat 💦"),
        Pair("cheering", "Fired Up determined 🔥")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chibi Customizer 🎨", fontWeight = FontWeight.Bold, color = DarkText) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = DarkText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // LIVE COMPANION PREVIEW STAGE
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, SoftPinkBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Live Dress-up Preview 👗",
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftGreyText,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    ChibiCompanionView(
                        gender = gender,
                        hairColorHex = hairColor,
                        outfitTheme = outfitTheme,
                        expression = testExpression,
                        modifier = Modifier.size(240.dp)
                    )
                }
            }

            // 1. CHOOSE NICKNAME / USERNAME
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Your Nickname (e.g. Senpai)") },
                placeholder = { Text("Master / Senpai") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chibi_username_input"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = SoftPinkBorder,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = SoftGreyText
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // 2. CHOOSE GENDER BASE
            Text(
                text = "Character Base Gender",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                modifier = Modifier.align(Alignment.Start)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("GIRL", "BOY").forEach { g ->
                    val isSelected = gender == g
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(if (isSelected) 2.dp else 0.dp, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                            )
                            .border(1.dp, if (isSelected) Color.Transparent else SoftPinkBorder, RoundedCornerShape(12.dp))
                            .clickable { gender = g }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (g == "GIRL") "👧 Chibi Girl" else "👦 Chibi Boy",
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else DarkText
                        )
                    }
                }
            }

            // 3. EYE-TEST / EXPRESSIONS
            Text(
                text = "Try expressions (Preview click)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                modifier = Modifier.align(Alignment.Start)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                expressionTestOptions.forEach { (expId, label) ->
                    val isSelected = testExpression == expId
                    Box(
                        modifier = Modifier
                            .shadow(if (isSelected) 1.dp else 0.dp, RoundedCornerShape(10.dp))
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                            )
                            .border(1.3.dp, if (isSelected) MaterialTheme.colorScheme.secondary else SoftPinkBorder, RoundedCornerShape(10.dp))
                            .clickable { testExpression = expId }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkText
                        )
                    }
                }
            }

            // 4. CHOOSE HAIR COLOR
            Text(
                text = "Anime Hair Color Dye 🧴",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                modifier = Modifier.align(Alignment.Start)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                hairColorOptions.forEach { (hex, label) ->
                    val isSelected = hairColor == hex
                    val colorSample = remember { Color(android.graphics.Color.parseColor(hex)) }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { hairColor = hex }
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(colorSample)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                                    shape = CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label.split(" ").last(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else SoftGreyText
                        )
                    }
                }
            }

            // 5. CHOOSE OUTFIT
            Text(
                text = "Outfit closet Wardrobe 👗",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                modifier = Modifier.align(Alignment.Start)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                outfitOptions.forEach { (outId, label) ->
                    val isSelected = outfitTheme == outId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(if (isSelected) 1.dp else 0.dp, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                            )
                            .border(1.3.dp, if (isSelected) MaterialTheme.colorScheme.primary else SoftPinkBorder, RoundedCornerShape(12.dp))
                            .clickable { outfitTheme = outId }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        RadioButton(
                            selected = isSelected,
                            onClick = { outfitTheme = outId },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // SAVE COSPLAY CONFIGURATION
            Button(
                onClick = {
                    val nextName = if (username.isBlank()) "Senpai" else username
                    val nextSettings = currentSettings.copy(
                        username = nextName,
                        gender = gender,
                        hairColor = hairColor,
                        outfitTheme = outfitTheme
                    )
                    viewModel.saveSettings(nextSettings)
                    // Trigger custom cute cheering reaction on home load
                    viewModel.updateCompanionExpression("excited")
                    viewModel.updateCompanionSpeech("Wow! My new cosplay style is gorgeous, $nextName! Thank you! 💖")
                    onBackClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .shadow(4.dp, RoundedCornerShape(14.dp))
                    .testTag("save_customizer_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Summon Cosplay Styling ✨", fontWeight = FontWeight.Black, fontSize = 15.sp)
            }
        }
    }
}
