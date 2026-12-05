package com.karasu256.auth.internal.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.DeleteTable
import androidx.room.RoomDatabase
import androidx.room.migration.AutoMigrationSpec

@Database(
    entities = [AuthTokenEntity::class, AccountEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2, spec = AppDatabase.DropUserProfile::class)],
)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun authTokenDao(): AuthTokenDao

    abstract fun accountDao(): AccountDao

    @DeleteTable(tableName = "user_profile")
    class DropUserProfile : AutoMigrationSpec
}
