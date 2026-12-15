package com.tecnobyte.fastrepairclient.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tecnobyte.fastrepairclient.data.local.entity.Area
import com.tecnobyte.fastrepairclient.data.local.entity.Incidencia
import com.tecnobyte.fastrepairclient.data.local.entity.Soporte
import com.tecnobyte.fastrepairclient.data.local.entity.Backup
import com.tecnobyte.fastrepairclient.data.local.dao.AreaDao
import com.tecnobyte.fastrepairclient.data.local.dao.BackupDao
import com.tecnobyte.fastrepairclient.data.local.dao.IncidenciaDao
import com.tecnobyte.fastrepairclient.data.local.dao.SoporteDao

@Database(entities = [Area::class, Soporte::class, Incidencia::class, Backup::class], version = 7)
abstract class AppDatabase : RoomDatabase() {
    abstract fun incidenciaDao(): IncidenciaDao
    abstract fun areaDao(): AreaDao
    abstract fun soporteDao(): SoporteDao
    abstract fun backupDao(): BackupDao
}
