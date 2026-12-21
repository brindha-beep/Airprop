package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.util.AirPropDateTime
import java.util.UUID

@Entity(tableName = "leads")
data class LeadEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val remoteId: String = UUID.randomUUID().toString(),
  val fullName: String,
  val mobileNumber: String,
  val email: String,
  val leadType: String,
  val preferredPropertyType: String = "Apartment",
  val budgetRange: String = "$500K - $1.5M",
  val preferredLocation: String = "Downtown Financial District",
  val pipelineStage: String = "New Lead",
  val leadSource: String = "Direct Inquiry",
  val assignedAgent: String = "Rahul Kumar",
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
  val leadCode: String = "#LD-2050",
  val requirements: String = "3BHK Apartment • 1,650+ sq ft",
  val leadOwner: String = "Arjun Mehta",
  val relatedBuyerInfo: String = "",
  val lastActivityLabel: String = "Last: ${AirPropDateTime.formatShortDate(AirPropDateTime.today())}",
  val nextFollowUpLabel: String = "Next: ${AirPropDateTime.formatDateDaysFromToday(1)}",
  val isOverdue: Boolean = false,
  val assignedDateLabel: String = AirPropDateTime.formatToday(),
)

@Entity(tableName = "properties")
data class PropertyEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val remoteId: String = UUID.randomUUID().toString(),
  val title: String,
  val propertyType: String,
  val listingType: String,
  val tagsCsv: String,
  val description: String,
  val address: String = "",
  val city: String = "",
  val neighborhood: String = "Downtown Financial District",
  val bedrooms: String = "3 BHK",
  val bathrooms: String = "2",
  val areaSqFt: String = "2,150 sq ft",
  val photoUrisCsv: String = "",
  val priceDisplay: String = "$1,450,000",
  val availabilityStatus: String = "Available",
  val createdAt: Long = System.currentTimeMillis(),
  val propertyCode: String = "PROP-MUM-1042",
  val floorLabel: String = "14th of 22 Floors",
  val facing: String = "West (Sea View)",
  val furnishing: String = "Semi-Furnished",
  val parkingLabel: String = "2 Covered • Semi",
  val ownershipType: String = "Freehold (Single Owner)",
  val propertySource: String = "Direct Owner",
  val ownerName: String = "Rajeshwar Kulkarni",
  val ownerContact: String = "+91 98204 51120",
  val ownerEmail: String = "r.kulkarni@meridian.in",
  val assignedAgent: String = "Priya Nair",
  val pricePerSqFt: String = "₹18,648 / sq.ft",
  val priceCrShort: String = "₹3.45 Cr",
  val verificationStatus: String = "Pending",
  val verificationNotes: String = "",
  val verificationPhotoAttached: Boolean = false,
  val availabilityWindow: String = "Immediate",
)

@Entity(tableName = "site_visits")
data class SiteVisitEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val remoteId: String = UUID.randomUUID().toString(),
  val leadId: Int,
  val leadName: String,
  val leadPhone: String,
  val propertyId: Int,
  val propertyTitle: String,
  val propertySummary: String,
  val visitDate: String,
  val visitTime: String,
  val assignedAgent: String,
  val visitType: String,
  val meetingLocation: String,
  val reminderPreference: String,
  val notes: String,
  val status: String = "Scheduled",
  val createdAt: Long = System.currentTimeMillis(),
  val visitCode: String = "VISIT-MUM-409",
  val buyerEmail: String = "ananya.sharma@gmail.com",
  val propertyLocation: String = "14B, Pali Hill Road, Bandra West, Mumbai",
  val propertyPriceShort: String = "₹3.45 Cr",
  val cancellationReason: String = "",
  val cancellationDetails: String = "",
  val rescheduleReason: String = "",
)

@Entity(tableName = "company_profile")
data class CompanyProfileEntity(
  @PrimaryKey val id: Int = 1,
  val companyName: String,
  val businessType: String,
  val registrationNumber: String,
  val website: String,
  val companyDescription: String,
  val companyEmail: String,
  val phoneNumber: String,
  val alternatePhoneNumber: String,
  val officeAddress: String,
  val city: String,
  val state: String,
  val pinCode: String,
  val logoUri: String = "",
  val isVerified: Boolean = true,
  val adminName: String,
  val adminEmail: String,
  val adminPhone: String,
  val adminRole: String,
  val workspaceName: String,
  val workspaceId: String,
  val workspaceStatus: String,
  val accountPlan: String,
  val registrationType: String = "RERA & GSTIN",
  val yearEstablished: String = "",
  val teamSize: String = "15–50 Employees",
  val selectedPlan: String = "Growth",
  val billingCycle: String = "Monthly",
)

@Entity(tableName = "branches")
data class BranchEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val branchName: String,
  val branchAddress: String,
  val branchContactNumber: String,
)

@Entity(tableName = "channel_partners")
data class ChannelPartnerEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val partnerCode: String,
  val initials: String,
  val avatarColorHex: Long,
  val fullName: String,
  val companyOrTagline: String,
  val partnerType: String,
  val role: String,
  val phone: String,
  val email: String,
  val reraId: String,
  val city: String,
  val associatedCompaniesSummary: String,
  val joinedDate: String,
  val verificationStatus: String,
  val inviteStatus: String,
  val isActive: Boolean = true,
  val photoUri: String = "",
)

@Entity(tableName = "independent_agents")
data class IndependentAgentEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val agentCode: String,
  val initials: String,
  val avatarColorHex: Long,
  val fullName: String,
  val serviceAreas: String,
  val experienceLabel: String,
  val specialization: String,
  val availability: String,
  val verificationStatus: String,
  val companiesCount: Int,
  val closedDealsCount: Int,
  val reraId: String,
  val phone: String,
  val photoUri: String = "",
)

@Entity(tableName = "invitations")
data class InvitationEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val recipientName: String,
  val companyOrRole: String,
  val email: String,
  val phone: String,
  val partnershipRole: String,
  val commissionPercent: String,
  val inviteExpiry: String,
  val assignedProjectScope: String,
  val invitationNote: String,
  val status: String,
  val sentDate: String,
  val statusDateLabel: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "team_member_invites")
data class TeamMemberInviteEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val employeeName: String,
  val employeeEmail: String,
  val department: String,
  val role: String,
  val reportingManager: String,
  val status: String,
)

@Entity(tableName = "employees")
data class EmployeeEntity(
  @PrimaryKey val email: String,
  val fullName: String,
  val phone: String = "",
  val department: String,
  val role: String,
  val reportingManager: String = "",
  val photoUri: String = "",
  val status: String = "Active",
)

@Entity(tableName = "verification_documents")
data class VerificationDocumentEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val partnerCode: String,
  val docTitle: String,
  val docMeta: String,
  val docStatus: String,
)

@Entity(tableName = "lead_activities")
data class LeadActivityEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val leadId: Int,
  val category: String,
  val title: String,
  val description: String,
  val actor: String,
  val timeLabel: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "follow_ups")
data class FollowUpEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val leadId: Int,
  val leadName: String,
  val leadCode: String,
  val followUpType: String,
  val dateLabel: String,
  val timeLabel: String,
  val reminderLabel: String,
  val notes: String,
  val status: String,
  val overdueLabel: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "lead_assignment_history")
data class LeadAssignmentHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val leadId: Int,
  val previousAssignee: String,
  val currentAssignee: String,
  val reason: String,
  val assignedBy: String,
  val dateLabel: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "buyers")
data class BuyerEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val buyerCode: String,
  val fullName: String,
  val phone: String,
  val email: String,
  val propertyType: String,
  val preferredLocations: String,
  val budgetMin: String,
  val budgetMax: String,
  val requirementSummary: String,
  val assignedAgent: String,
  val status: String = "Active",
  val notes: String = "",
  val interestedPropertyTitle: String = "The Meridian Loft 12A",
  val interestedPropertyMeta: String = "Bandra West • ₹3.25 Cr",
  val interestedPropertyStatus: String = "Shortlisted • Visit Completed",
  val profilePhotoUri: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "sellers")
data class SellerEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val sellerCode: String,
  val fullName: String,
  val phone: String,
  val email: String,
  val city: String,
  val category: String = "Residential",
  val listedPropertiesCount: Int = 1,
  val inquiriesCount: Int = 8,
  val assignedAgent: String = "Rahul Kumar",
  val verificationStatus: String = "Verified",
  val mandateNotes: String = "",
  val profilePhotoUri: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "communication_records")
data class CommunicationRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val entityType: String,
  val entityId: Int,
  val commType: String,
  val dateLabel: String,
  val summary: String,
  val loggedBy: String = "Rahul Kumar",
  val nextFollowUpHint: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "company_relationships")
data class CompanyRelationshipEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val partnerCode: String,
  val companyName: String,
  val roleTierLabel: String,
  val permissionsSummary: String,
  val joinedDate: String,
  val leadsReferredCount: Int,
  val status: String,
  val historyMeta: String,
  val historyDateLabel: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "property_documents")
data class PropertyDocumentEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val propertyId: Int,
  val title: String,
  val fileName: String,
  val status: String = "Pending",
  val photoAttached: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "property_activities")
data class PropertyActivityEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val propertyId: Int,
  val title: String,
  val subtitle: String,
  val dotColorType: String = "blue",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "visit_feedbacks")
data class VisitFeedbackEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val visitId: Int,
  val overallRating: String,
  val interestLevel: String,
  val suitability: String,
  val customerComments: String,
  val additionalNotes: String = "",
  val submittedAtLabel: String = AirPropDateTime.formatToday(),
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "visit_follow_ups")
data class VisitFollowUpEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val visitId: Int,
  val title: String,
  val dateLabel: String,
  val timeLabel: String,
  val assignedEmployee: String,
  val notes: String,
  val status: String = "Pending",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "transactions")
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val remoteId: String = UUID.randomUUID().toString(),
  val txnCode: String,
  val dateLabel: String,
  val propertyId: Int,
  val propertyTitle: String,
  val propertyLocation: String,
  val buyerName: String,
  val buyerPhone: String,
  val sellerName: String,
  val sellerPhone: String,
  val assignedEmployee: String,
  val channelPartner: String,
  val dealAttribution: String,
  val amountFull: String,
  val amountShort: String,
  val dealStage: String,
  val commissionRate: String = "[__ % — Pending Policy]",
  val totalCommission: String = "[₹ Placeholder — TBD]",
  val commissionTerms: String = "[Per Confirmed Agreement]",
  val approvalStatus: String = "Pending Approval",
  val payoutStatus: String = "Pending Payout",
  val employeeShareLabel: String = "[__ % — Placeholder]",
  val employeeAmountLabel: String = "[₹ TBD]",
  val partnerShareLabel: String = "[__ % — Placeholder]",
  val partnerAmountLabel: String = "[₹ TBD]",
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "transaction_timelines")
data class TransactionTimelineEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val transactionId: Int,
  val title: String,
  val subtitle: String,
  val dotColorType: String = "blue",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "commission_approval_history")
data class CommissionApprovalHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val transactionId: Int,
  val requestCode: String,
  val title: String,
  val subtitle: String,
  val dotColorType: String = "amber",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "commission_payouts")
data class CommissionPayoutEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val transactionId: Int,
  val txnCode: String,
  val propertyShort: String,
  val recipientLabel: String,
  val amountLabel: String,
  val payoutDate: String,
  val paymentReference: String,
  val status: String = "Pending",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notifications")
data class NotificationEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val category: String,
  val title: String,
  val summary: String,
  val detailBody: String,
  val timeLabel: String,
  val isRead: Boolean = false,
  val relatedTransactionCode: String = "",
  val relatedPropertyTitle: String = "",
  val relatedLeadBuyer: String = "",
  val assignedEmployee: String = "",
  val targetRoute: String = "dashboard",
  val createdAt: Long = System.currentTimeMillis(),
)

