package com.example.myspecial.quoteapplication.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.myspecial.quoteapplication.R

val fontRoboto = FontFamily(
    Font(R.font.roboto_light, FontWeight.Light),
    Font(R.font.roboto_regular, FontWeight.Normal),
    Font(R.font.roboto_medium, FontWeight.Medium),
    Font(R.font.roboto_bold, FontWeight.Bold),
    Font(R.font.roboto_extrabold, FontWeight.ExtraBold),
    Font(R.font.roboto_semibold, FontWeight.SemiBold),
    Font(R.font.roboto_black,FontWeight.Black),
    Font(R.font.roboto_thin,FontWeight.Thin)
)
@Composable
fun RobotoThin(text:String,modifier: Modifier,fontSize:Int){
    Text(text, fontFamily = fontRoboto, fontWeight = FontWeight.Thin, modifier = modifier, fontSize = fontSize.sp)
}
@Composable
fun RobotoExtraLight(text:String,modifier: Modifier,fontSize:Int){
    Text(text, fontFamily = fontRoboto, fontWeight = FontWeight.ExtraLight, modifier = modifier, fontSize = fontSize.sp)
}
@Composable
fun RobotoLight(text:String,modifier: Modifier,fontSize:Int){
    Text(text, fontFamily = fontRoboto, fontWeight = FontWeight.Light,modifier = modifier, fontSize = fontSize.sp)
}
@Composable
fun RobotoRegular(text:String,modifier: Modifier,fontSize:Int){
    Text(text, fontFamily = fontRoboto, fontWeight = FontWeight.Normal,modifier = modifier, fontSize = fontSize.sp)
}
@Composable
fun RobotoMedium(text:String,modifier: Modifier,fontSize:Int){
    Text(text, fontFamily = fontRoboto, fontWeight = FontWeight.Medium,modifier = modifier, fontSize = fontSize.sp)
}
@Composable
fun RobotoSemiBold(text:String,modifier: Modifier,fontSize:Int){
    Text(text, fontFamily = fontRoboto, fontWeight = FontWeight.SemiBold,modifier = modifier, fontSize = fontSize.sp)
}
@Composable
fun RobotoBold(text:String,modifier: Modifier,fontSize:Int){
    Text(text, fontFamily = fontRoboto, fontWeight = FontWeight.Bold,modifier = modifier, fontSize = fontSize.sp)
}
@Composable
fun RobotoExtraBold(text:String,modifier: Modifier,fontSize:Int){
    Text(text, fontFamily = fontRoboto, fontWeight = FontWeight.ExtraBold,modifier = modifier, fontSize = fontSize.sp)
}
@Composable
fun RobotoBlack(text:String,modifier: Modifier,fontSize:Int){
    Text(text, fontFamily = fontRoboto, fontWeight = FontWeight.Black,modifier = modifier, fontSize = fontSize.sp)
}