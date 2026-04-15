package com.example.a214592_mrnelson_lab3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a214592_mrnelson_lab3.ui.theme.A214592_MrNelson_Lab3Theme

//untuk urus News list
data class NewsItemData(
    val imageRes: Int,
    val status: String,
    val statusColor: Color,
    val title: String,
    val description: String = "Sila klik pautan untuk membaca artikel penuh mengenai berita ini untuk memastikan kesahihannya." //lab 3
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A214592_MrNelson_Lab3Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background //lab 3 add theme background color
                ) {
                    VerifiNewsMainScreen()
                }
            }
        }
    }
}

@Composable
fun VerifiNewsMainScreen() {
    var showLoginDialog by remember { mutableStateOf(false) }
    var loggedInUser by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }

    //maklumat news
    // lab 3 specific descriptions
    val allNews = listOf(
        NewsItemData(R.drawable.bantuan_tunai, "SAHIH (TRUE)", Color(0xFF69F0AE), "Bantuan tunai e-dompet fasa 2 mula disalurkan", "Kerajaan telah mengesahkan bahawa fasa ke-2 akan mula dikreditkan pada hujung bulan ini."),
        NewsItemData(R.drawable.berita_tol_percuma, "PALSU (FAKE)", Color(0xFFFF5252), "Dakwaan tol percuma sempena cuti sekolah", "Kementerian Kerja Raya menafikan mesej tular mengenai pemberian tol percuma pada minggu ini."),
        NewsItemData(R.drawable.lalu_selat_hormuz, "SAHIH (TRUE)", Color(0xFF69F0AE), "Kapal milik Malaysia dibenarkan melalui Selat Hormuz", "Kementerian Luar Negeri mengesahkan laluan kapal dagang Malaysia adalah selamat."),
        NewsItemData(R.drawable.harga_petrol, "PALSU (FAKE)", Color(0xFFFF5252), "Maklumat harga minyak yang menggunakan logo TV3", "Pihak TV3 menafikan grafik harga minyak tersebut dikeluarkan oleh pihak mereka."),
        NewsItemData(R.drawable.berita_ribut_petir, "PALSU (FAKE)", Color(0xFFFF5252), "Tular mesej amaran ribut petir di WhatsApp: Ini fakta sebenar", "MetMalaysia menyatakan mesej amaran yang tular itu adalah palsu dan disebarkan oleh pihak tidak bertanggungjawab.")
    )

    val filteredNews = allNews.filter {
        it.title.contains(searchQuery, ignoreCase = true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState()), //boleh scroll kebawah ke atas
            horizontalAlignment = Alignment.CenterHorizontally,
            //verticalArrangement = Arrangement.Top
        ) {
            HeaderSection(
                loggedInUser = loggedInUser,
                onLoginClick = { showLoginDialog = true }
            )
            //Passing the state down using parameters
            SearchBarSection(
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it }
            )
            if (searchQuery.isEmpty()) {
                FeaturedNewsSection()
            }
            NewsListSection(newsItems = filteredNews)
        }

        if (showLoginDialog){
            LoginDialog(
                onDismiss = { showLoginDialog = false },
                onLoginSuccess = { username ->
                    loggedInUser = username
                    showLoginDialog = false
                }
            )
        }
    }
}

// Part 1: Header
@Composable
fun HeaderSection(loggedInUser: String, onLoginClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.menu_icon),
            contentDescription = "Menu Icon",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(28.dp)
                .align(Alignment.CenterStart)
        )
        Column (
            modifier = Modifier.align(alignment = Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.verifinews_logo),
                    contentDescription = "VerifiNews Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "erifiNews",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground, //lab 3
                    letterSpacing = 1.sp
                )
            }
            Text(
                text = "A214592",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground //lab 3
            )
        }
        if (loggedInUser.isNotEmpty()) {
            Text(
                text = "Hi, $loggedInUser!",
                color = MaterialTheme.colorScheme.primary, //lab 3
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        } else {
            Button(
                onClick = onLoginClick,
                modifier = Modifier.align(Alignment.CenterEnd),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary) //lab 3
            ) {
                Text("Log In", color = MaterialTheme.colorScheme.onPrimary) //lab 3
            }
        }
    }
}

@Composable
fun SearchBarSection(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary) //lab 3
            .height(72.dp), // Slightly increased height to give the pill some breathing room
        contentAlignment = Alignment.Center // buat search bar center
    ) {
        TextField(
            //label = R.string.search_text,
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text(
                text = stringResource(R.string.search_cari_berita), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),) }, //lab 3
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(30.dp)), // bentuk rounded pill
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Search
            ),
            // Overriding color default Material 3
            // 👉 CHANGED: Updated all TextField colors to use onPrimary theme color
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                unfocusedContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,
                cursorColor = MaterialTheme.colorScheme.onPrimary
            )
        )
    }
}

// Part 3: Featured News
@Composable
fun FeaturedNewsSection() {
    //lab 3 tambah Card (surround)
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = R.drawable.berita_ribut_petir),
                contentDescription = "Featured News Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Gradient overlay instead of a solid black box
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f)),
                            startY = 150f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "PALSU (FAKE)",
                    color = Color(0xFFFF5252), // A slightly softer, modern red
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tular mesej amaran ribut petir di WhatsApp: Ini fakta sebenar",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 24.sp
                )
            }
        }
    }
}

// Part 4 & 5: News List
@Composable
fun NewsListSection(newsItems: List<NewsItemData>) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Semakan Fakta Terkini",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        newsItems.forEach { item ->
            NewsListItem(
                imageRes = item.imageRes,
                status = item.status,
                statusColor = item.statusColor,
                title = item.title,
                description = item.description // lab 3 Passed description to the item
            )
        }
    }
}

@Composable
fun NewsListItem(imageRes: Int, status: String, statusColor: Color, title: String, description: String) {

    var expanded by remember { mutableStateOf(false) } //lab 3

//lab 3 tambah card
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp) // Increased spacing between list items
            .clickable { expanded = !expanded }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    //sampai sini ubah
    ) {
        Column ( //lab 3 tambah column
            modifier = Modifier
                .padding(12.dp)
        ){
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = "Thumbnail",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(85.dp)
                        .clip(RoundedCornerShape(16.dp)) // Rounded thumbnails
                )
                Spacer(modifier = Modifier.width(16.dp)) // Breathing room between image and text
                Column(
                    modifier = Modifier.weight(1f) // Ensures text doesn't push past screen bounds
                ) {
                    Text(
                        text = status,
                        color = statusColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = title,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, //lab 3// Slightly dimmed white for softer contrast
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = if (expanded) Int.MAX_VALUE else 2, //lab 3// Prevents text from becoming too long and messy
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // lab 3 The description text that only appears when 'expanded' is true (Task 3)
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun LoginDialog(onDismiss: () -> Unit, onLoginSuccess: (String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Log Masuk VerifiNews") },
        text = {
            Column {
                TextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(text = stringResource(R.string.nama_pengguna)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next // Moves to password field
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(text = stringResource(R.string.kata_laluan)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done // Closes keyboard
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (username.isNotBlank()) {
                        onLoginSuccess(username)
                    }
                }
            ) {
                Text("Log Masuk")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun VerifiNewsMainScreenPreview() {
    A214592_MrNelson_Lab3Theme {
        VerifiNewsMainScreen()
    }
}