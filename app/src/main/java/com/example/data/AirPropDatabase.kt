package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
  version = 5,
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
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
