package xyz.okot.uploader.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.koin.compose.viewmodel.koinViewModel
import xyz.okot.uploader.browse.UploadListScreenRoot
import xyz.okot.uploader.browse.UploadListViewModel
import xyz.okot.uploader.theme.PhotoUploaderTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhotoUploaderTheme {
                val viewModel = koinViewModel<UploadListViewModel>()
                UploadListScreenRoot(viewModel)
            }
        }
    }
}