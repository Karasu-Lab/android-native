package com.karasu256.karasulab.init

import com.karasu256.karasulab.R
import com.karasu256.auth.Session
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AppInitializer @Inject constructor(
    private val session: Session,
) : IInitializable {
    override suspend fun init() {
        session.isSignedIn.first()
    }

    override fun getStepInfo(): StepInfo = StepInfo(
        titleRes = R.string.step_app_title,
        descriptionRes = R.string.step_app_description,
    )
}
