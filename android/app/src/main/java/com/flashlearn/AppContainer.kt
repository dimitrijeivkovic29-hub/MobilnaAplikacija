package com.flashlearn

import android.content.Context
import com.flashlearn.data.api.ApiClient
import com.flashlearn.data.api.FlashLearnApi
import com.flashlearn.data.local.TokenDataStore
import com.flashlearn.data.repository.AuthRepository
import com.flashlearn.data.repository.FavoriteRepository
import com.flashlearn.data.repository.FlashcardRepository
import com.flashlearn.data.repository.StudyRepository
import com.flashlearn.data.repository.UserRepository
import com.flashlearn.data.repository.WordSearchRepository

class AppContainer(context: Context) {

    val tokenDataStore = TokenDataStore(context.applicationContext)
    private val api: FlashLearnApi = ApiClient.create(tokenDataStore)

    val authRepository = AuthRepository(api, tokenDataStore)
    val userRepository = UserRepository(api)
    val flashcardRepository = FlashcardRepository(api)
    val favoriteRepository = FavoriteRepository(api)
    val studyRepository = StudyRepository(api)
    val wordSearchRepository = WordSearchRepository(api)
}
