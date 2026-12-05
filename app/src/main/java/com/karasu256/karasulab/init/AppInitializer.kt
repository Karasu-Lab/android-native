package com.karasu256.karasulab.init

import com.karasu256.auth.Session
import com.karasu256.karasulab.R
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class AppInitializer
@Inject
constructor(
    private val session: Session,
) : IInitializable {
    override suspend fun init() {
        session.isSignedIn.first()
    }

    override fun getStepInfo(): StepInfo =
        StepInfo(
            titleRes = R.string.step_app_title,
            descriptionRes = R.string.step_app_description,
        )
}
