package com.example.myspecial.quoteapplication.screens

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myspecial.quoteapplication.components.RobotoSemiBold
import com.example.myspecial.quoteapplication.models.Cloths
import com.example.myspecial.quoteapplication.models.FirebaseConnect


@Composable
fun ClothList(
    modifier: Modifier,
    navController: NavHostController,
    onClick: (pId: Float) -> Unit,
    cloths: List<Cloths>

) {
    val viewModel = viewModel<FirebaseConnect>()
    val isLoading by viewModel.isLoading.collectAsState()
    val endReached by viewModel.endReached.collectAsState()
    val listState = rememberLazyGridState()

    if (cloths.isEmpty() && !isLoading) {

        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            RobotoSemiBold("No items to be found",Modifier,22)
        }

    }
    if (isLoading && cloths.isNotEmpty()) {

        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator(Modifier.size(20.dp)) }

    }
    if (isLoading && cloths.isNotEmpty()) {

        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator(Modifier.size(20.dp)) }

    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        verticalArrangement = Arrangement.Center,
        horizontalArrangement = Arrangement.SpaceEvenly,
        state = listState,
    ) {
        items(cloths, key = { it.productId!! }) { cloth ->
            ClothsLisItem(cloth, navController, onClick = onClick, modifier = modifier)
        }


    }


    LaunchedEffect(listState) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val visibleItemsInfo = layoutInfo.visibleItemsInfo
            if (visibleItemsInfo.isNotEmpty()) {
                val lastVisibleItemIndex = visibleItemsInfo.last().index
                lastVisibleItemIndex >= cloths.size - 1
            } else {
                false
            }
        }.collect { shouldLoadMore ->
            if (shouldLoadMore && !isLoading && !endReached) {
                viewModel.loadMoreData()
                Log.d("ClothsList: ", "$cloths")
            }
        }
    }
}