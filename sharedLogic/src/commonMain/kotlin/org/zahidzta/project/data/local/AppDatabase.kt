package org.zahidzta.project.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import org.zahidzta.project.data.local.dao.NoteDao
import org.zahidzta.project.data.local.dao.TaskItemDao
import org.zahidzta.project.data.local.entity.NoteEntity
import org.zahidzta.project.data.local.entity.TaskItemEntity

@Database(
    entities = [
        NoteEntity::class,
        TaskItemEntity::class
    ],
    version = 5,
    exportSchema = false
)
@ConstructedBy(AppDatabaseConstructor::class)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun taskItemDao(): TaskItemDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_notes_type_created_at` ON `notes` (`type`, `created_at`)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_notes_calendar_connected` ON `notes` (`calendar_connected`)")
                connection.execSQL("DROP INDEX IF EXISTS `index_task_items_note_id`")
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_task_items_note_id_order_index` ON `task_items` (`note_id`, `order_index`)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE `notes` ADD COLUMN `page_background_color` INTEGER NOT NULL DEFAULT 4278913807")
                connection.execSQL("ALTER TABLE `notes` ADD COLUMN `note_color` INTEGER NOT NULL DEFAULT 4279900718")
                connection.execSQL("ALTER TABLE `notes` ADD COLUMN `text_color` INTEGER NOT NULL DEFAULT 4294111989")
                connection.execSQL("ALTER TABLE `notes` ADD COLUMN `note_style` TEXT NOT NULL DEFAULT 'FOLDED'")
                connection.execSQL(
                    """
                    UPDATE `notes` SET
                        `note_color` = CASE `background_id`
                            WHEN 'bg_1' THEN 4279900718
                            WHEN 'bg_2' THEN 4279640382
                            WHEN 'bg_3' THEN 4279186528
                            WHEN 'bg_4' THEN 4283643011
                            WHEN 'bg_5' THEN 4281085012
                            WHEN 'style_1' THEN 4280032290
                            WHEN 'style_2' THEN 4281216570
                            ELSE `note_color`
                        END,
                        `note_style` = CASE WHEN `type` = 'WIDGET' THEN 'CLASSIC' ELSE 'FOLDED' END,
                        `page_background_color` = CASE WHEN `type` = 'WIDGET' THEN 0 ELSE `page_background_color` END
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE `task_items` ADD COLUMN `is_from_calendar` INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}

@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
