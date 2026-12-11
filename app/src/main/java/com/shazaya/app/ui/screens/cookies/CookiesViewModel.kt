package com.shazaya.app.ui.screens.cookies

import androidx.lifecycle.ViewModel
import com.shazaya.app.data.prefs.CookieStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CookiesViewModel @Inject constructor(
    val cookieStore: CookieStore
) : ViewModel()
