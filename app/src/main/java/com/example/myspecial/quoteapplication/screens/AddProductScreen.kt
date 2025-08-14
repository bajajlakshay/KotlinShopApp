package com.example.myspecial.quoteapplication.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myspecial.quoteapplication.components.fontRoboto
import com.example.myspecial.quoteapplication.models.Cloths
import com.example.myspecial.quoteapplication.models.FirebaseConnect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProduct() {
    val context = LocalContext.current
    var imageLink by remember { mutableStateOf("") }
    var productName by remember { mutableStateOf("") }
    var productId by remember { mutableStateOf("") }
    var Rating by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    val configuration = LocalConfiguration.current
    val height = configuration.screenHeightDp
    val width = configuration.screenWidthDp
    val viewModel = viewModel<FirebaseConnect>()
    val addProductOnClick = {

        if (productId.isNotEmpty()&&imageLink.isNotEmpty()&&productName.isNotEmpty()&&Rating.isNotEmpty()&&price.isNotEmpty()&&description.isNotEmpty()) {
            val newProduct = Cloths(
                name = productName,
                price = price.toDoubleOrNull(),
                description = description,
                clothUrl = imageLink,
                productId = productId.toDoubleOrNull(),
                rating = Rating.toFloatOrNull()
            )
            viewModel.addProduct(newProduct)
            Toast.makeText(context,"Product added successfully",Toast.LENGTH_SHORT).show()
            Log.d(
                "addproduct: ", "$newProduct ${viewModel.addProduct(newProduct)}"
            )
        } else {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()

        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Add Product Details", fontFamily = fontRoboto, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                }
            )
        },
        modifier = Modifier
    ){  values ->
        Surface(Modifier.fillMaxSize().padding(values)) {
            Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()){
                Column(
                    Modifier  .verticalScroll(rememberScrollState(),true)
                        .height((height * 0.75).dp)
                        .width((width * 0.9).dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                    CommonTextField(
                        value = imageLink,
                        placeholder = "Enter ProductId",
                        onValueChange = { imageLink = it },
                        modifier = Modifier.weight(1f),
                        label = "ImageLink"
                    )
                    Spacer(Modifier.padding(5.dp))
                    CommonTextField(
                        value = productId,
                        onValueChange = { productId = it },
                        modifier = Modifier.weight(1f),
                        placeholder = "Enter ProductId",
                        label = "ProductId",
                    )
                    Spacer(Modifier.padding(5.dp))

                    CommonTextField(
                        value = productName,
                        onValueChange = { productName = it },
                        modifier = Modifier.weight(1f),
                        placeholder = "Enter Product Name",
                        label = "Product Name",
                    )
                    Spacer(Modifier.padding(5.dp))

                    CommonTextField(
                        value = price,
                        onValueChange = { price = it },
                        modifier = Modifier.weight(1f),
                        placeholder = "Enter Price",
                        label = "Price",
                    )
                    Spacer(Modifier.padding(5.dp))

                    CommonTextField(
                        value = Rating,
                        onValueChange = { Rating = it },
                        modifier = Modifier.weight(1f),
                        placeholder = "Enter Rating",
                        label = "Rating",
                    )
                    Spacer(Modifier.padding(5.dp))

                    CommonTextField(
                        value = description,
                        onValueChange = { description = it },
                        modifier = Modifier.weight(1f),
                        placeholder = "Enter Description",
                        label = "Description",
                    )
                    Spacer(Modifier.padding(20.dp))
                    Button (
                            onClick = { addProductOnClick() },Modifier.width((width*0.7).dp).height((height*0.09).dp).weight(1f)
                        ) {
                            Text("Add product", fontFamily = fontRoboto, fontWeight = FontWeight.SemiBold)
                        }
                }
            }

        }
    }
}


@Composable
fun CommonTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .height(5.dp)
            .fillMaxWidth().imePadding(),
        singleLine = true,
        placeholder = { Text(placeholder, fontFamily = fontRoboto) },
        label = { Text(label, fontFamily = fontRoboto) },

    )
}
