package com.example.ratewise

import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ratewise.rates.RateRepository
import com.example.ratewise.rates.FileRateStore
import com.example.ratewise.rates.FrankfurterSource
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.ratewise.ui.theme.RatewiseTheme

class MainActivity : ComponentActivity() {
    companion object {
        internal var sourceFactory: (() -> com.example.ratewise.rates.CurrencySource)? = null
    }
    private val model by viewModels<ConversionViewModel> {
        viewModelFactory {
            initializer {
                val repository = sourceFactory?.let { RateRepository(it()) }
                    ?: RateRepository(FrankfurterSource(), store = FileRateStore(noBackupFilesDir))
                ConversionViewModel(
                    createSavedStateHandle(), repository, Locale.getDefault()
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        model.onStart()
    }

    override fun onStop() {
        if (!isChangingConfigurations) model.onBackground()
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RatewiseTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CurrencySelectionScreen(Modifier.padding(innerPadding), model)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CurrencySelectionPreview() {
    RatewiseTheme {
        CurrencySelectionScreen()
    }
}
