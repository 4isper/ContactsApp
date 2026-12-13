package com.m4isper.contactsapp.domain.usecase.settings

import com.m4isper.contactsapp.domain.model.settings.SwipeAction
import com.m4isper.contactsapp.domain.repository.settings.ListSettings

class SetSwipeStartActionUseCase(
    private val repository: ListSettings,
) {
    suspend operator fun invoke(action: SwipeAction) = repository.setSwipeStartAction(action)
}
