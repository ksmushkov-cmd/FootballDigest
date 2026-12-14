package com.example.footballdigest.di

import androidx.room.Room
import com.example.footballdigest.data.local.AppDatabase
import com.example.footballdigest.data.local.MatchDao
import com.example.footballdigest.data.remote.FootballApi
import com.example.footballdigest.data.repository.FootballRepositoryImpl
import com.example.footballdigest.domain.repository.FootballRepository
import com.example.footballdigest.domain.usecase.GetFavoritesUseCase
import com.example.footballdigest.domain.usecase.GetMatchByIdUseCase
import com.example.footballdigest.domain.usecase.GetMatchesUseCase
import com.example.footballdigest.domain.usecase.ToggleFavoriteUseCase
import com.example.footballdigest.ui.favorites.FavoritesViewModel
import com.example.footballdigest.ui.matchdetail.MatchDetailViewModel
import com.example.footballdigest.ui.matches.MatchesViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val networkModule = module {
    single {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("X-Auth-Token", "0cdf0cc4f91f40f6a0a71688972d5ba8")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }
    single {
        Retrofit.Builder()
            .baseUrl("https://api.football-data.org/v4/")
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    single { get<Retrofit>().create(FootballApi::class.java) }
}

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "football_digest.db"
        ).fallbackToDestructiveMigration().build()
    }
    single<MatchDao> { get<AppDatabase>().matchDao() }
}

val repositoryModule = module {
    single<FootballRepository> { FootballRepositoryImpl(get(), get()) }
}

val useCaseModule = module {
    factory { GetMatchesUseCase(get()) }
    factory { ToggleFavoriteUseCase(get()) }
    factory { GetFavoritesUseCase(get()) }
    factory { GetMatchByIdUseCase(get()) }
}

val viewModelModule = module {
    viewModelOf(::MatchesViewModel)
    viewModelOf(::FavoritesViewModel)
    viewModelOf(::MatchDetailViewModel)
}

val appModule = module {
    includes(
        networkModule,
        databaseModule,
        repositoryModule,
        useCaseModule,
        viewModelModule
    )
}