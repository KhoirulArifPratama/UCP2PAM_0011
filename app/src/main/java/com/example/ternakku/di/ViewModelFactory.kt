package com.example.ternakku.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Factory generik supaya pembuatan ViewModel tetap manual (tanpa Hilt/Dagger)
 * tetapi bisa menerima dependency dari [ServiceLocator].
 */
fun <VM : ViewModel> viewModelFactory(create: () -> VM): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = create() as T
    }
