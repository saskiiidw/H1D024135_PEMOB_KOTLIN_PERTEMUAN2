package com.pemmob.saskia.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.pemmob.saskia.R
import com.pemmob.saskia.data.model.Product
import com.pemmob.saskia.ui.viewmodel.ProductUiState
import com.pemmob.saskia.ui.viewmodel.ProductViewModel
import com.pemmob.saskia.util.JualanConstants.BASE_URL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailProductScreen(
    productId: Int,
    navController: NavController?,
    viewModel: ProductViewModel
) {
    val context = LocalContext.current

    val uiState by viewModel.uiState.collectAsState()

    var quantity by rememberSaveable {
        mutableStateOf(1)
    }

    when (val state = uiState) {

        is ProductUiState.Loading -> {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is ProductUiState.Error -> {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Error: ${state.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        is ProductUiState.Success -> {

            val product = state.products.find {
                it.id == productId
            }

            if (product == null) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Produk tidak ditemukan.")
                }

            } else {

                StatelessDetailProduct(
                    product = product,
                    quantity = quantity,
                    onQuantityChange = { newQuantity ->
                        quantity = newQuantity
                    },
                    onBackClick = {
                        navController?.popBackStack()
                    },
                    onAddToCartClick = {
                        Toast.makeText(
                            context,
                            "Membeli sebanyak $quantity",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatelessDetailProduct(
    product: Product,
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    onBackClick: () -> Unit,
    onAddToCartClick: () -> Unit
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Detail Produk")
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(
                    rememberScrollState()
                )
        ) {

            val imageModel: Any =
                if (product.img == "dummy_product") {
                    R.drawable.dummy_product
                } else {
                    "$BASE_URL/img/${product.img}"
                }

            // FOTO PRODUK
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.TopCenter
            ) {

                AsyncImage(
                    model = imageModel,
                    contentDescription = product.name,
                    modifier = Modifier
                        .size(160.dp)
                        .clip(
                            RoundedCornerShape(8.dp)
                        )
                        .background(Color.White),
                    contentScale = ContentScale.Fit
                )
            }

            // INFORMASI PRODUK
            Column(
                modifier = Modifier.padding(
                    all = 16.dp
                )
            ) {

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Rp ${product.price}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = "Deskripsi",
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = product.description ?: ""
                )

                Text(
                    text = "Stok: ${product.stock}"
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                // GARIS PEMISAH SEPERTI PADA MODUL
                Divider()

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                // JUMLAH BELI
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text("Jumlah Beli")

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        FilledTonalIconButton(
                            onClick = {
                                if (quantity > 1) {
                                    onQuantityChange(
                                        quantity - 1
                                    )
                                }
                            },
                            enabled = quantity > 1
                        ) {
                            Text("-")
                        }

                        Text(
                            text = quantity.toString(),
                            modifier = Modifier.padding(
                                horizontal = 16.dp
                            )
                        )

                        FilledTonalIconButton(
                            onClick = {
                                if (
                                    quantity < product.stock
                                ) {
                                    onQuantityChange(
                                        quantity + 1
                                    )
                                }
                            },
                            enabled =
                                quantity < product.stock
                        ) {
                            Text("+")
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                // TOMBOL TAMBAH KE KERANJANG
                Button(
                    onClick = onAddToCartClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled =
                        product.stock > 0 &&
                                quantity > 0
                ) {
                    Text("Tambah ke Keranjang")
                }
            }
        }
    }
}