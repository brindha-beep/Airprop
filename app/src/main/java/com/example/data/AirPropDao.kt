package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AirPropDao {
  @Query("SELECT * FROM leads ORDER BY createdAt DESC")
  fun getAllLeads(): Flow<List<LeadEntity>>

  @Query("SELECT COUNT(*) FROM leads")
  suspend fun getLeadCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLead(lead: LeadEntity): Long

  @Update
  suspend fun updateLead(lead: LeadEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLeads(leads: List<LeadEntity>)

  @Query("DELETE FROM leads")
  suspend fun clearLeads()

  @Transaction
  suspend fun replaceLeads(leads: List<LeadEntity>) {
    clearLeads()
    if (leads.isNotEmpty()) insertLeads(leads)
  }

  @Query("DELETE FROM leads WHERE id = :id")
  suspend fun deleteLeadById(id: Int)

  @Query("SELECT * FROM properties ORDER BY createdAt DESC")
  fun getAllProperties(): Flow<List<PropertyEntity>>

  @Query("SELECT COUNT(*) FROM properties")
  suspend fun getPropertyCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProperty(property: PropertyEntity): Long

  @Update
  suspend fun updateProperty(property: PropertyEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProperties(properties: List<PropertyEntity>)

  @Query("DELETE FROM properties")
  suspend fun clearProperties()

  @Transaction
  suspend fun replaceProperties(properties: List<PropertyEntity>) {
    clearProperties()
    if (properties.isNotEmpty()) insertProperties(properties)
  }

  @Query("DELETE FROM properties WHERE id = :id")
  suspend fun deletePropertyById(id: Int)

  @Query("SELECT * FROM site_visits ORDER BY createdAt DESC")
  fun getAllSiteVisits(): Flow<List<SiteVisitEntity>>

  @Query("SELECT COUNT(*) FROM site_visits")
  suspend fun getSiteVisitCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSiteVisit(visit: SiteVisitEntity): Long

  @Update
  suspend fun updateSiteVisit(visit: SiteVisitEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSiteVisits(visits: List<SiteVisitEntity>)

  @Query("DELETE FROM site_visits")
  suspend fun clearSiteVisits()

  @Transaction
  suspend fun replaceSiteVisits(visits: List<SiteVisitEntity>) {
    clearSiteVisits()
    if (visits.isNotEmpty()) insertSiteVisits(visits)
  }

  @Query("SELECT * FROM company_profile WHERE id = 1 LIMIT 1")
  fun getCompanyProfile(): Flow<CompanyProfileEntity?>

  @Query("SELECT COUNT(*) FROM company_profile")
  suspend fun getCompanyProfileCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCompanyProfile(profile: CompanyProfileEntity)

  @Update
  suspend fun updateCompanyProfile(profile: CompanyProfileEntity)

  @Query("SELECT * FROM branches ORDER BY id ASC")
  fun getAllBranches(): Flow<List<BranchEntity>>

  @Query("SELECT COUNT(*) FROM branches")
  suspend fun getBranchCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBranch(branch: BranchEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBranches(branches: List<BranchEntity>)

  @Query("DELETE FROM branches")
  suspend fun clearBranches()

  @Transaction
  suspend fun replaceBranches(branches: List<BranchEntity>) {
    clearBranches()
    if (branches.isNotEmpty()) insertBranches(branches)
  }

  // Channel Partners
  @Query("SELECT * FROM channel_partners ORDER BY id ASC")
  fun getAllChannelPartners(): Flow<List<ChannelPartnerEntity>>

  @Query("SELECT COUNT(*) FROM channel_partners")
  suspend fun getChannelPartnerCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertChannelPartner(partner: ChannelPartnerEntity): Long

  @Update
  suspend fun updateChannelPartner(partner: ChannelPartnerEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertChannelPartners(partners: List<ChannelPartnerEntity>)

  @Query("DELETE FROM channel_partners")
  suspend fun clearChannelPartners()

  @Transaction
  suspend fun replaceChannelPartners(partners: List<ChannelPartnerEntity>) {
    clearChannelPartners()
    if (partners.isNotEmpty()) insertChannelPartners(partners)
  }

  // Independent Agents
  @Query("SELECT * FROM independent_agents ORDER BY id ASC")
  fun getAllIndependentAgents(): Flow<List<IndependentAgentEntity>>

  @Query("SELECT COUNT(*) FROM independent_agents")
  suspend fun getIndependentAgentCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertIndependentAgent(agent: IndependentAgentEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertIndependentAgents(agents: List<IndependentAgentEntity>)

  @Query("DELETE FROM independent_agents")
  suspend fun clearIndependentAgents()

  @Transaction
  suspend fun replaceIndependentAgents(agents: List<IndependentAgentEntity>) {
    clearIndependentAgents()
    if (agents.isNotEmpty()) insertIndependentAgents(agents)
  }

  // Invitations
  @Query("SELECT * FROM invitations ORDER BY createdAt DESC")
  fun getAllInvitations(): Flow<List<InvitationEntity>>

  @Query("SELECT COUNT(*) FROM invitations")
  suspend fun getInvitationCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertInvitation(invitation: InvitationEntity): Long

  @Update
  suspend fun updateInvitation(invitation: InvitationEntity)

  // Team Member Invites
  @Query("SELECT * FROM team_member_invites ORDER BY id ASC")
  fun getAllTeamInvites(): Flow<List<TeamMemberInviteEntity>>

  @Query("SELECT COUNT(*) FROM team_member_invites")
  suspend fun getTeamInviteCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTeamInvite(invite: TeamMemberInviteEntity): Long

  @Query("SELECT * FROM employees ORDER BY fullName ASC")
  fun getAllEmployees(): Flow<List<EmployeeEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertEmployee(employee: EmployeeEntity)

  @Query("DELETE FROM employees WHERE email = :email")
  suspend fun deleteEmployee(email: String)

  @Query("DELETE FROM employees")
  suspend fun clearEmployees()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEmployees(employees: List<EmployeeEntity>)

  @Transaction
  suspend fun replaceEmployees(employees: List<EmployeeEntity>) {
    clearEmployees()
    if (employees.isNotEmpty()) insertEmployees(employees)
  }

  // Verification Documents
  @Query("SELECT * FROM verification_documents ORDER BY id ASC")
  fun getAllVerificationDocuments(): Flow<List<VerificationDocumentEntity>>

  @Query("SELECT COUNT(*) FROM verification_documents")
  suspend fun getVerificationDocumentCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVerificationDocument(doc: VerificationDocumentEntity): Long

  // Lead Activities
  @Query("SELECT * FROM lead_activities ORDER BY createdAt DESC")
  fun getAllLeadActivities(): Flow<List<LeadActivityEntity>>

  @Query("SELECT COUNT(*) FROM lead_activities")
  suspend fun getLeadActivityCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLeadActivity(activity: LeadActivityEntity): Long

  // Follow-ups
  @Query("SELECT * FROM follow_ups ORDER BY createdAt DESC")
  fun getAllFollowUps(): Flow<List<FollowUpEntity>>

  @Query("SELECT COUNT(*) FROM follow_ups")
  suspend fun getFollowUpCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFollowUp(followUp: FollowUpEntity): Long

  @Update
  suspend fun updateFollowUp(followUp: FollowUpEntity)

  // Lead Assignment History
  @Query("SELECT * FROM lead_assignment_history ORDER BY createdAt DESC")
  fun getAllLeadAssignmentHistory(): Flow<List<LeadAssignmentHistoryEntity>>

  @Query("SELECT COUNT(*) FROM lead_assignment_history")
  suspend fun getLeadAssignmentHistoryCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLeadAssignmentHistory(entry: LeadAssignmentHistoryEntity): Long

  // Buyers
  @Query("SELECT * FROM buyers ORDER BY createdAt DESC")
  fun getAllBuyers(): Flow<List<BuyerEntity>>

  @Query("SELECT COUNT(*) FROM buyers")
  suspend fun getBuyerCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBuyer(buyer: BuyerEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBuyers(buyers: List<BuyerEntity>)

  @Query("DELETE FROM buyers")
  suspend fun clearBuyers()

  @Transaction
  suspend fun replaceBuyers(buyers: List<BuyerEntity>) {
    clearBuyers()
    if (buyers.isNotEmpty()) insertBuyers(buyers)
  }

  @Update
  suspend fun updateBuyer(buyer: BuyerEntity)

  // Sellers
  @Query("SELECT * FROM sellers ORDER BY createdAt DESC")
  fun getAllSellers(): Flow<List<SellerEntity>>

  @Query("SELECT COUNT(*) FROM sellers")
  suspend fun getSellerCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSeller(seller: SellerEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSellers(sellers: List<SellerEntity>)

  @Query("DELETE FROM sellers")
  suspend fun clearSellers()

  @Transaction
  suspend fun replaceSellers(sellers: List<SellerEntity>) {
    clearSellers()
    if (sellers.isNotEmpty()) insertSellers(sellers)
  }

  @Update
  suspend fun updateSeller(seller: SellerEntity)

  // Communication Records
  @Query("SELECT * FROM communication_records ORDER BY createdAt DESC")
  fun getAllCommunicationRecords(): Flow<List<CommunicationRecordEntity>>

  @Query("SELECT COUNT(*) FROM communication_records")
  suspend fun getCommunicationRecordCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCommunicationRecord(record: CommunicationRecordEntity): Long

  // Company Relationships
  @Query("SELECT * FROM company_relationships ORDER BY id ASC")
  fun getAllCompanyRelationships(): Flow<List<CompanyRelationshipEntity>>

  @Query("SELECT COUNT(*) FROM company_relationships")
  suspend fun getCompanyRelationshipCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCompanyRelationship(rel: CompanyRelationshipEntity): Long

  @Update
  suspend fun updateCompanyRelationship(rel: CompanyRelationshipEntity)

  // Property Documents
  @Query("SELECT * FROM property_documents ORDER BY id ASC")
  fun getAllPropertyDocuments(): Flow<List<PropertyDocumentEntity>>

  @Query("SELECT COUNT(*) FROM property_documents")
  suspend fun getPropertyDocumentCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPropertyDocument(doc: PropertyDocumentEntity): Long

  @Update
  suspend fun updatePropertyDocument(doc: PropertyDocumentEntity)

  // Property Activities
  @Query("SELECT * FROM property_activities ORDER BY createdAt DESC")
  fun getAllPropertyActivities(): Flow<List<PropertyActivityEntity>>

  @Query("SELECT COUNT(*) FROM property_activities")
  suspend fun getPropertyActivityCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPropertyActivity(activity: PropertyActivityEntity): Long

  // Visit Feedbacks
  @Query("SELECT * FROM visit_feedbacks ORDER BY createdAt DESC")
  fun getAllVisitFeedbacks(): Flow<List<VisitFeedbackEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVisitFeedback(feedback: VisitFeedbackEntity): Long

  // Visit Follow-ups
  @Query("SELECT * FROM visit_follow_ups ORDER BY createdAt DESC")
  fun getAllVisitFollowUps(): Flow<List<VisitFollowUpEntity>>

  @Query("SELECT COUNT(*) FROM visit_follow_ups")
  suspend fun getVisitFollowUpCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVisitFollowUp(followUp: VisitFollowUpEntity): Long

  @Update
  suspend fun updateVisitFollowUp(followUp: VisitFollowUpEntity)

  // Transactions
  @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
  fun getAllTransactions(): Flow<List<TransactionEntity>>

  @Query("SELECT COUNT(*) FROM transactions")
  suspend fun getTransactionCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransaction(transaction: TransactionEntity): Long

  @Update
  suspend fun updateTransaction(transaction: TransactionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransactions(transactions: List<TransactionEntity>)

  @Query("DELETE FROM transactions")
  suspend fun clearTransactions()

  @Transaction
  suspend fun replaceTransactions(transactions: List<TransactionEntity>) {
    clearTransactions()
    if (transactions.isNotEmpty()) insertTransactions(transactions)
  }

  // Transaction Timelines
  @Query("SELECT * FROM transaction_timelines ORDER BY createdAt DESC")
  fun getAllTransactionTimelines(): Flow<List<TransactionTimelineEntity>>

  @Query("SELECT COUNT(*) FROM transaction_timelines")
  suspend fun getTransactionTimelineCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransactionTimeline(entry: TransactionTimelineEntity): Long

  // Commission Approval History
  @Query("SELECT * FROM commission_approval_history ORDER BY createdAt DESC")
  fun getAllCommissionApprovalHistory(): Flow<List<CommissionApprovalHistoryEntity>>

  @Query("SELECT COUNT(*) FROM commission_approval_history")
  suspend fun getCommissionApprovalHistoryCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCommissionApprovalHistory(entry: CommissionApprovalHistoryEntity): Long

  // Commission Payouts
  @Query("SELECT * FROM commission_payouts ORDER BY createdAt DESC")
  fun getAllCommissionPayouts(): Flow<List<CommissionPayoutEntity>>

  @Query("SELECT COUNT(*) FROM commission_payouts")
  suspend fun getCommissionPayoutCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCommissionPayout(payout: CommissionPayoutEntity): Long

  @Update
  suspend fun updateCommissionPayout(payout: CommissionPayoutEntity)

  // Notifications
  @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
  fun getAllNotifications(): Flow<List<NotificationEntity>>

  @Query("SELECT COUNT(*) FROM notifications")
  suspend fun getNotificationCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertNotification(notification: NotificationEntity): Long

  @Update
  suspend fun updateNotification(notification: NotificationEntity)

  @Query("UPDATE notifications SET isRead = 1")
  suspend fun markAllNotificationsRead()

  @Query("DELETE FROM notifications WHERE id = :id")
  suspend fun deleteNotificationById(id: Int)
}

