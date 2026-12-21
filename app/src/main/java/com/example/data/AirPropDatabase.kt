package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    LeadEntity::class,
    PropertyEntity::class,
    SiteVisitEntity::class,
    CompanyProfileEntity::class,
    BranchEntity::class,
    ChannelPartnerEntity::class,
    IndependentAgentEntity::class,
    InvitationEntity::class,
    TeamMemberInviteEntity::class,
    EmployeeEntity::class,
    VerificationDocumentEntity::class,
    LeadActivityEntity::class,
    FollowUpEntity::class,
    LeadAssignmentHistoryEntity::class,
    BuyerEntity::class,
    SellerEntity::class,
    CommunicationRecordEntity::class,
    CompanyRelationshipEntity::class,
    PropertyDocumentEntity::class,
    PropertyActivityEntity::class,
    VisitFeedbackEntity::class,
    VisitFollowUpEntity::class,
    TransactionEntity::class,
    TransactionTimelineEntity::class,
    CommissionApprovalHistoryEntity::class,
    CommissionPayoutEntity::class,
    NotificationEntity::class,
  ],
  version = 8,
  exportSchema = false,
)
abstract class AirPropDatabase : RoomDatabase() {
  abstract fun airPropDao(): AirPropDao

  companion object {
    @Volatile
    private var INSTANCE: AirPropDatabase? = null

    fun getInstance(context: Context): AirPropDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AirPropDatabase::class.java,
          "airprop_database",
        )
          .addMigrations(MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { INSTANCE = it }
      }
    }

    private val MIGRATION_5_6 = object : Migration(5, 6) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE channel_partners ADD COLUMN photoUri TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE buyers ADD COLUMN profilePhotoUri TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE sellers ADD COLUMN profilePhotoUri TEXT NOT NULL DEFAULT ''")
        db.execSQL(
          "CREATE TABLE IF NOT EXISTS employees (" +
            "email TEXT NOT NULL, fullName TEXT NOT NULL, phone TEXT NOT NULL, department TEXT NOT NULL, " +
            "role TEXT NOT NULL, reportingManager TEXT NOT NULL, photoUri TEXT NOT NULL, status TEXT NOT NULL, " +
            "PRIMARY KEY(email))",
        )
      }
    }

    private val MIGRATION_6_7 = object : Migration(6, 7) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE properties ADD COLUMN remoteId TEXT NOT NULL DEFAULT ''")
      }
    }

    private val MIGRATION_7_8 = object : Migration(7, 8) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE leads ADD COLUMN remoteId TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE site_visits ADD COLUMN remoteId TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE transactions ADD COLUMN remoteId TEXT NOT NULL DEFAULT ''")
      }
    }
  }
}
