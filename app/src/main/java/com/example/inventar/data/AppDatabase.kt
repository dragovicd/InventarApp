package com.example.inventar.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Item::class,
        Radnik::class,
        OsnovnoSredstvoLokacija::class,
        OsnovnoSredstvoLista::class,
        Korisnik::class
    ],
    version = 31,       // ✔ povecaj ako mijenjas strukturu
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun itemDao(): ItemDao
    abstract fun radnikDao(): RadnikDao
    abstract fun osnovnoSredstvoLokacijaDao(): OsnovnoSredstvoLokacijaDao
    abstract fun osnovnoSredstvoListaDao(): OsnovnoSredstvoListaDao
    abstract fun korisnikDao(): KorisnikDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "inventar.db"
                )
                    .fallbackToDestructiveMigration()

                    // ✔ seed korisnika — ovo se pokreće samo kada se baza PRVI PUT kreira
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)

                            db.execSQL("""
                                INSERT INTO korisnici (radnikR, lozinka, privilegija)
                                VALUES ('R730', 'Elas2025', 1)
                            """.trimIndent())

                            db.execSQL("""
                                INSERT INTO korisnici (radnikR, lozinka, privilegija)
                                VALUES ('R748', 'Elas2025', 1)
                            """.trimIndent())

                            db.execSQL("""
                                INSERT INTO korisnici (radnikR, lozinka, privilegija)
                                VALUES ('R747', 'Elas2025', 1)
                            """.trimIndent())


                        }
                    })

                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
