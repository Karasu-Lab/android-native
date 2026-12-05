package com.karasu256.karasulab.init

import com.karasu256.auth.firebase.FirebaseRepository
import com.karasu256.karasulab.R
import com.karasu256.utils.logging.Log
import com.karasu256.utils.logging.LogSink
import javax.inject.Inject

class FirebaseInitializer
@Inject
constructor(
    private val firebaseRepository: FirebaseRepository,
    private val logSink: LogSink,
) : IInitializable {
    override suspend fun init() {
        Log.install(logSink)
        firebaseRepository.initialize()
    }

    override fun getStepInfo(): StepInfo =
        StepInfo(
            titleRes = R.string.step_firebase_title,
            descriptionRes = R.string.step_firebase_description,
        )
}
