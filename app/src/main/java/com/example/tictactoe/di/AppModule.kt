package com.example.tictactoe.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import data.repository.GameRepository
import data.repository.InMemoryGameRepository
import game.engine.DefaultGameEngine
import game.engine.GameEngine
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindGameEngine(impl: DefaultGameEngine): GameEngine

    @Binds
    @Singleton
    abstract fun bindGameRepository(impl: InMemoryGameRepository): GameRepository
}
