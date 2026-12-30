package my.utem.ftmk.dailywatercalculatorintake.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_history")
data class WaterHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "date")
    val date: String,

    @ColumnInfo(name = "amount_ml")
    val amountMl: Int,

    @ColumnInfo(name = "goal_ml")
    val goalMl: Int
) {
    val percentage: Int
        get() = if (goalMl > 0) ((amountMl.toDouble() / goalMl.toDouble()) * 100).toInt() else 0
}
