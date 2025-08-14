package com.example.myspecial.quoteapplication.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomBottomSheet(
    IconOne: ImageVector,
    IconTwo: ImageVector,
    sheetState: SheetState,
    isOpenSheet: Boolean,
    heading: String,
    optionOneTxt: String,
    optionTwoTxt: String,
    onClickBtn1: () -> Unit,
    onClickBtn2: () -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val height = configuration.screenHeightDp
    val width = configuration.screenWidthDp
    ModalBottomSheet(onDismissRequest = { sheetState }, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .paddingFromBaseline(bottom = 45.dp)
                .height((height * 0.30).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(heading, fontSize = 24.sp, fontFamily = fontRoboto)
            Spacer(Modifier.padding(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        onClickBtn1()
                        isOpenSheet
                    }) {
                    Icon(
                        IconOne,
                        contentDescription = "",
                        modifier = Modifier
                            .padding(5.dp)
                            .size(80.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onTertiary,
                                shape = CircleShape
                            )
                            .padding(10.dp)
                    )
                    Button(onClick = {
                        onClickBtn1()
                        isOpenSheet
                    }
                    ) {

                        RobotoSemiBold(optionOneTxt, Modifier, 16)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                    onClickBtn2()
                    isOpenSheet
                }) {
                    Icon(
                        IconTwo,
                        contentDescription = "",
                        modifier = Modifier
                            .padding(5.dp)
                            .size(80.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onTertiary,
                                shape = CircleShape
                            )
                            .padding(10.dp)
                    )
                    Button(onClick = {
                        onClickBtn2()
                        isOpenSheet
                    }) {

                        RobotoSemiBold(optionTwoTxt, Modifier, 16)
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NameChangeDailog(
    onDismissRequest: () -> Unit,
    name: MutableState<String>,
    sheetState: SheetState,
    isOpenSheet: Boolean,
    optionOneTxt: String,
    optionTwoTxt: String,
    toastMsgOne: String,
    toastMsgTwo: String,
    onClickBtn1: () -> Unit,
    onClickBtn2: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val height = configuration.screenHeightDp
    val width = configuration.screenWidthDp
    val context = LocalContext.current
    BasicAlertDialog (
        onDismissRequest = { onDismissRequest() }, modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.onSecondary,
                shape = RoundedCornerShape(10)
            )
            .size(height = (height * 0.3).dp, width = (width * 0.9).dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            RobotoBold("Update Name",Modifier,16)
            Spacer(Modifier.padding(5.dp))
            OutlinedTextField(
                value = name.value,
                onValueChange = { name.value = it },
                placeholder = { RobotoRegular("Enter Your Name", Modifier, 18) },
                modifier = Modifier.padding(5.dp),
                singleLine = true,
                textStyle = TextStyle(color = MaterialTheme.colorScheme.inverseSurface, fontFamily = fontRoboto, fontWeight = FontWeight.Medium, fontSize = 18.sp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        onClickBtn1()
                        isOpenSheet
                        Toast.makeText(context, toastMsgOne, Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.padding(horizontal = 5.dp)
                ) { RobotoSemiBold(optionOneTxt, Modifier, 14) }
                Button(
                    onClick = {
                        onClickBtn2()
                        isOpenSheet
                        Toast.makeText(context, toastMsgTwo, Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.padding()
                ) { RobotoSemiBold(optionTwoTxt, Modifier, 14) }
            }
        }
    }
}