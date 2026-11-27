package com.artscope.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.artscope.app.ui.gallery.GalleryScreen
import com.artscope.app.ui.gallery.GalleryViewModel
import com.artscope.app.ui.theme.ArtScopeTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GalleryViewModel by viewModels {
        GalleryViewModel.factory((application as ArtScopeApp).container.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            ArtScopeTheme {
                GalleryScreen(viewModel)
            }
        }
    }
}
