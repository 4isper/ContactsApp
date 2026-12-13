package com.m4isper.contactsapp.data.repository

import com.m4isper.contactsapp.data.datasource.GroupStyleDataSource
import com.m4isper.contactsapp.domain.model.group.GroupStyle
import com.m4isper.contactsapp.domain.repository.GroupStyleRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow

/** Оформление групп: цвет и иконка хранятся локально. */
@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class GroupStyleRepositoryImpl(
    private val dataSource: GroupStyleDataSource,
) : GroupStyleRepository {
    override val styles: Flow<Map<String, GroupStyle>> = dataSource.styles

    override suspend fun setStyle(
        key: String,
        style: GroupStyle?,
    ) = dataSource.setStyle(key, style)
}
