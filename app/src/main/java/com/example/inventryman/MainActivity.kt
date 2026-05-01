package com.example.inventryman

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.example.inventryman.data.db.AppDatabase
import com.example.inventryman.data.repository.BillRepository
import com.example.inventryman.navigation.AppNavGraph
import com.example.inventryman.ui.billing.BillViewModel
import com.example.inventryman.ui.theme.InventryManTheme

class MainActivity : ComponentActivity() {

    private lateinit var billViewModel: BillViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val repository = BillRepository(db.billDao())
        billViewModel = ViewModelProvider(this, BillViewModel.Factory(repository))[BillViewModel::class.java]

        setContent {
            InventryManTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AppNavGraph(
                        navController = navController,
                        billViewModel = billViewModel
                    )
                }
            }
        }
    }
}
