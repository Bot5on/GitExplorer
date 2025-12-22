package com.example.gitexplorer.di

import android.content.Context
import androidx.room.Room
import com.example.gitexplorer.data.GitRepository
import com.example.gitexplorer.data.GitRepositoryImpl
import com.example.gitexplorer.data.api.GitHubApi
import com.example.gitexplorer.data.db.AppDatabase
import com.example.gitexplorer.data.db.BookmarkDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            // GitHub требует заголовок Accept и User-Agent
            val request = chain.request().newBuilder()
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "GitExplorerAndroid/1.0")
                .build()
            chain.proceed(request)
        }
        .build()

    @Provides
    @Singleton
    fun provideGitHubApi(client: OkHttpClient): GitHubApi = Retrofit.Builder()
        .baseUrl("https://api.github.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GitHubApi::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@param:ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "gitexplorer.db").build()

    @Provides
    fun provideBookmarkDao(db: AppDatabase): BookmarkDao = db.bookmarkDao()

    @Provides
    @Singleton
    fun provideRepository(impl: GitRepositoryImpl): GitRepository = impl
}
