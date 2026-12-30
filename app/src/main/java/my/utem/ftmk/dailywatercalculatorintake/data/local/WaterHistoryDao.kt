package my.utem.ftmk.dailywatercalculatorintake.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface WaterHistoryDao {

    @Query("SELECT * FROM water_history ORDER BY id DESC")
    suspend fun getAllHistory(): List<WaterHistoryEntity>

    @Query("SELECT * FROM water_history WHERE date = :date LIMIT 1")
    suspend fun getHistoryByDate(date: String): WaterHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: WaterHistoryEntity)

    @Update
    suspend fun updateHistory(item: WaterHistoryEntity)

    @Query("DELETE FROM water_history WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM water_history")
    suspend fun deleteAll()
}
