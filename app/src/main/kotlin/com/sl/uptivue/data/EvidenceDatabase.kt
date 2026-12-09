package com.sl.uptivue.data

import android.content.Context
import android.os.SystemClock
import androidx.room.*
import com.sl.uptivue.data.network.AvailabilityDao
import com.sl.uptivue.data.network.AvailabilityContractRow
import com.sl.uptivue.data.network.AvailabilityObservationRow
import com.sl.uptivue.data.network.AVAILABILITY_MIGRATION
import com.sl.uptivue.core.evidence.EvidenceFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "test_evidence", indices = [Index(value = ["evidenceId"], unique = true)])
data class TestEvidenceRow(
    @PrimaryKey(autoGenerate = true) val sequence: Long = 0,
    val evidenceId: String,
    val source: String,
    val provenance: String,
    val wallTimeMillis: Long,
    val elapsedRealtimeMillis: Long,
    val sessionId: String,
    val outcome: String,
    val coverage: String,
)

@Dao
abstract class TestEvidenceDao {
    @Query("SELECT * FROM test_evidence ORDER BY sequence DESC LIMIT 100")
    abstract fun history(): Flow<List<TestEvidenceRow>>

    @Query("SELECT COUNT(*) FROM test_evidence")
    protected abstract suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insert(row: TestEvidenceRow)

    @Transaction
    open suspend fun record(row: TestEvidenceRow): Boolean {
        if (count() >= 100) return false
        insert(row)
        return true
    }

    @Query("DELETE FROM test_evidence")
    abstract suspend fun deleteTests()
}

@Database(entities = [TestEvidenceRow::class, AvailabilityContractRow::class, AvailabilityObservationRow::class], version = 2, exportSchema = true)
abstract class EvidenceDatabase : RoomDatabase() {
    abstract fun tests(): TestEvidenceDao
    abstract fun availability(): AvailabilityDao
}

@Module
@InstallIn(SingletonComponent::class)
object EvidenceModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): EvidenceDatabase =
        Room.databaseBuilder(context, EvidenceDatabase::class.java, "evidence.db")
            .addMigrations(AVAILABILITY_MIGRATION)
            .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
            .build()

    @Provides
    fun dao(database: EvidenceDatabase): TestEvidenceDao = database.tests()

    @Provides
    fun availability(database: EvidenceDatabase): AvailabilityDao = database.availability()
}

@Singleton
class EvidenceRepository @Inject constructor(private val dao: TestEvidenceDao) {
    private val sessionId = UUID.randomUUID()
    val history = dao.history()

    suspend fun recordTest(): Boolean {
        val evidence = EvidenceFactory.storageTest(
            System.currentTimeMillis(), SystemClock.elapsedRealtime(), sessionId,
        )
        return dao.record(TestEvidenceRow(
            evidenceId = evidence.id.toString(),
            source = evidence.source.name,
            provenance = evidence.provenance.name,
            wallTimeMillis = evidence.wallTimeMillis,
            elapsedRealtimeMillis = evidence.elapsedRealtimeMillis,
            sessionId = evidence.sessionId.toString(),
            outcome = evidence.outcome.name,
            coverage = evidence.coverage.name,
        ))
    }

    suspend fun deleteTests() = dao.deleteTests()
}
