package com.m4isper.contactsapp.data.repository

import com.m4isper.contactsapp.data.datasource.GroupLayoutDataSource
import com.m4isper.contactsapp.domain.model.group.GroupLayout
import com.m4isper.contactsapp.domain.repository.GroupLayoutRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow

/** Порядок групп: хранится локально. */
@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class GroupLayoutRepositoryImpl(
    private val dataSource: GroupLayoutDataSource,
) : GroupLayoutRepository {
    override val layout: Flow<GroupLayout> = dataSource.layout

    override suspend fun setOrder(order: List<String>) = dataSource.setOrder(order)

    override suspend fun setPinned(
        key: String,
        pinned: Boolean,
    ) = dataSource.setPinned(key, pinned)

    override suspend fun setHidden(
        key: String,
        hidden: Boolean,
    ) = dataSource.setHidden(key, hidden)
}
