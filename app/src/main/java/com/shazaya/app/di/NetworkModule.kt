package com.shazaya.app.di

import android.content.Context
import com.shazaya.app.data.prefs.CookieStore
import com.shazaya.app.data.prefs.SettingsDataStore
import com.shazaya.app.data.prefs.VaultPrefs
import com.shazaya.app.data.remote.YtDlpEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    @Provides
    @Singleton
    fun provideCookieStore(@ApplicationContext context: Context): CookieStore =
        CookieStore(context)

    @Provides
    @Singleton
    fun provideYtDlpEngine(
        @ApplicationContext context: Context,
        cookieStore: CookieStore
    ): YtDlpEngine = YtDlpEngine(context, cookieStore)

    @Provides
    @Singleton
    fun provideSettingsDataStore(@ApplicationContext context: Context): SettingsDataStore =
        SettingsDataStore(context)

    @Provides
    @Singleton
    fun provideVaultPrefs(@ApplicationContext context: Context): VaultPrefs =
        VaultPrefs(context)
}
