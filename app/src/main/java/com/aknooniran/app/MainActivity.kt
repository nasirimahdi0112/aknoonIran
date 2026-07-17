package com.aknooniran.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.aknooniran.app.data.DataStoreManager
import com.aknooniran.app.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    
    lateinit var dataStoreManager: DataStoreManager
        private set
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize DataStoreManager
        dataStoreManager = DataStoreManager(applicationContext)
        
        setContent {
            AppNavigation(dataStoreManager = dataStoreManager)
        }
    }
}
