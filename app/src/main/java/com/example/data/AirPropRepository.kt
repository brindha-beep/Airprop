package com.example.data

import android.net.Uri
import com.example.util.AirPropDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class AirPropRepository(
  private val dao: AirPropDao,
  private val sessionPrefs: SessionPreferences,
  private val apiClient: AirPropApiClient? = null,
) {
  val hasRemoteApi: Boolean get() = apiClient != null

  val leads: Flow<List<LeadEntity>> = dao.getAllLeads()
  val properties: Flow<List<PropertyEntity>> = dao.getAllProperties()
  val siteVisits: Flow<List<SiteVisitEntity>> = dao.getAllSiteVisits()
  val companyProfile: Flow<CompanyProfileEntity?> = dao.getCompanyProfile()
  val branches: Flow<List<BranchEntity>> = dao.getAllBranches()
  val channelPartners: Flow<List<ChannelPartnerEntity>> = dao.getAllChannelPartners()
  val independentAgents: Flow<List<IndependentAgentEntity>> = dao.getAllIndependentAgents()
  val invitations: Flow<List<InvitationEntity>> = dao.getAllInvitations()
  val teamInvites: Flow<List<TeamMemberInviteEntity>> = dao.getAllTeamInvites()
  val employees: Flow<List<EmployeeEntity>> = dao.getAllEmployees()
  val verificationDocuments: Flow<List<VerificationDocumentEntity>> = dao.getAllVerificationDocuments()
  val leadActivities: Flow<List<LeadActivityEntity>> = dao.getAllLeadActivities()
  val followUps: Flow<List<FollowUpEntity>> = dao.getAllFollowUps()
  val leadAssignmentHistory: Flow<List<LeadAssignmentHistoryEntity>> = dao.getAllLeadAssignmentHistory()
  val buyers: Flow<List<BuyerEntity>> = dao.getAllBuyers()
  val sellers: Flow<List<SellerEntity>> = dao.getAllSellers()
  val communicationRecords: Flow<List<CommunicationRecordEntity>> = dao.getAllCommunicationRecords()
  val companyRelationships: Flow<List<CompanyRelationshipEntity>> = dao.getAllCompanyRelationships()
  val propertyDocuments: Flow<List<PropertyDocumentEntity>> = dao.getAllPropertyDocuments()
  val propertyActivities: Flow<List<PropertyActivityEntity>> = dao.getAllPropertyActivities()
  val visitFeedbacks: Flow<List<VisitFeedbackEntity>> = dao.getAllVisitFeedbacks()
  val visitFollowUps: Flow<List<VisitFollowUpEntity>> = dao.getAllVisitFollowUps()
  val transactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()
  val transactionTimelines: Flow<List<TransactionTimelineEntity>> = dao.getAllTransactionTimelines()
  val commissionApprovalHistory: Flow<List<CommissionApprovalHistoryEntity>> = dao.getAllCommissionApprovalHistory()
  val commissionPayouts: Flow<List<CommissionPayoutEntity>> = dao.getAllCommissionPayouts()
  val notifications: Flow<List<NotificationEntity>> = dao.getAllNotifications()
  val notificationPreferences: Flow<NotificationPreferencesState> = sessionPrefs.notificationPrefsFlow
  val session: Flow<SessionState> = sessionPrefs.sessionFlow

  suspend fun ensureSeeded() {
    val today = AirPropDateTime.today()
    fun dateOffset(days: Long): String = AirPropDateTime.formatDate(today.plusDays(days))
    fun shortDateOffset(days: Long): String = AirPropDateTime.formatShortDate(today.plusDays(days))
    fun dateTimeOffset(days: Long, time: String): String = "${dateOffset(days)} • $time"

    if (dao.getCompanyProfileCount() == 0) {
      dao.upsertCompanyProfile(
        CompanyProfileEntity(
          id = 1,
          companyName = "Harborview Realty",
          businessType = "Real Estate Brokerage",
          registrationNumber = "REG-CA-2019-88412",
          website = "www.harborviewrealty.com",
          companyDescription = "Full-service residential and commercial real estate brokerage serving Bay Area investors, homeowners, and corporate tenants.",
          companyEmail = "hello@harborviewrealty.com",
          phoneNumber = "+1 (415) 555-0192",
          alternatePhoneNumber = "+1 (415) 555-0148",
          officeAddress = "450 Market St, Suite 300, San Francisco, CA",
          city = "San Francisco",
          state = "CA",
          pinCode = "94111",
          logoUri = "",
          isVerified = true,
          adminName = "Arjun Mehta",
          adminEmail = "arjun@harborviewrealty.com",
          adminPhone = "+1 (415) 555-0192",
          adminRole = "Company Administrator",
          workspaceName = "Harborview Realty Workspace",
          workspaceId = "WS-AP-9042",
          workspaceStatus = "Active",
          accountPlan = "Enterprise Plan • 32 Active Seats",
          registrationType = "RERA & GSTIN",
          yearEstablished = "",
          teamSize = "15–50 Employees",
          selectedPlan = "Growth",
          billingCycle = "Monthly",
        ),
      )
    }

    if (dao.getBranchCount() == 0) {
      dao.insertBranch(
        BranchEntity(
          branchName = "Downtown Financial District",
          branchAddress = "450 Market St, Suite 300, San Francisco, CA",
          branchContactNumber = "+1 (415) 555-0195",
        ),
      )
    }

    var firstLeadId = 1
    if (dao.getLeadCount() == 0) {
      val now = System.currentTimeMillis()
      firstLeadId = dao.insertLead(
        LeadEntity(
          leadCode = "#LD-2048",
          fullName = "Ananya Sharma",
          mobileNumber = "+91 98765 43210",
          email = "ananya.sharma@email.com",
          leadType = "Buyer",
          preferredPropertyType = "3BHK Apartment",
          budgetRange = "₹1 Cr – ₹2.5 Cr",
          preferredLocation = "Bandra West, Mumbai",
          requirements = "3BHK Apartment • 1,650+ sq ft • East-facing",
          pipelineStage = "Qualified",
          leadSource = "Website",
          assignedAgent = "Rahul Kumar",
          leadOwner = "Arjun Mehta",
          relatedBuyerInfo = "Buyer #BY-412 • Pre-approved Home Loan",
          notes = "Prefers east-facing higher floor with pre-approved home loan.",
          lastActivityLabel = "Last: ${shortDateOffset(-2)}",
          nextFollowUpLabel = "Next: ${dateOffset(1)}",
          assignedDateLabel = dateOffset(-14),
          createdAt = now,
        ),
      ).toInt()
      dao.insertLead(
        LeadEntity(
          leadCode = "#LD-2047",
          fullName = "Vikram Malhotra",
          mobileNumber = "+91 98201 55412",
          email = "vikram.malhotra@email.com",
          leadType = "Buyer",
          preferredPropertyType = "4BHK Villa",
          budgetRange = "₹3.2 Cr",
          preferredLocation = "Juhu, Mumbai",
          requirements = "4BHK Villa • Private Courtyard • Sea Breeze",
          pipelineStage = "Site Visit Scheduled",
          leadSource = "Channel Partner",
          assignedAgent = "Sara Lin",
          leadOwner = "Arjun Mehta",
          relatedBuyerInfo = "Buyer #BY-408 • Cash Buyer",
          notes = "Interested in Oakridge Villas Unit 4B tour.",
          lastActivityLabel = "Last: ${shortDateOffset(-1)}",
          nextFollowUpLabel = "Next: ${dateOffset(2)}",
          assignedDateLabel = dateOffset(-13),
          createdAt = now - 60000L,
        ),
      )
      dao.insertLead(
        LeadEntity(
          leadCode = "#LD-2046",
          fullName = "Sophia Chen",
          mobileNumber = "+91 99104 77821",
          email = "sophia.chen@email.com",
          leadType = "Buyer",
          preferredPropertyType = "3BHK Sea-View",
          budgetRange = "₹2.4 Cr",
          preferredLocation = "Downtown Financial District",
          requirements = "3BHK Sea-View • 2,100 sq ft • High Floor",
          pipelineStage = "Negotiation",
          leadSource = "Referral",
          assignedAgent = "Alex Mercer",
          leadOwner = "Arjun Mehta",
          lastActivityLabel = "Last: ${shortDateOffset(-2)}",
          nextFollowUpLabel = "Next: ${dateOffset(3)}",
          assignedDateLabel = dateOffset(-15),
          createdAt = now - 120000L,
        ),
      )
      dao.insertLead(
        LeadEntity(
          leadCode = "#LD-2045",
          fullName = "Rohan Deshmukh",
          mobileNumber = "+91 97654 11209",
          email = "rohan.deshmukh@email.com",
          leadType = "Buyer",
          preferredPropertyType = "2BHK Apartment",
          budgetRange = "₹95L",
          preferredLocation = "Koregaon Park, Pune",
          requirements = "2BHK Apartment • Ready to Move",
          pipelineStage = "New",
          leadSource = "Walk-in",
          assignedAgent = "Priya Nair",
          leadOwner = "Arjun Mehta",
          lastActivityLabel = "Last: ${shortDateOffset(-4)}",
          nextFollowUpLabel = "Overdue: ${dateOffset(-1)}",
          isOverdue = true,
          assignedDateLabel = dateOffset(-12),
          createdAt = now - 180000L,
        ),
      )
      dao.insertLead(
        LeadEntity(
          leadCode = "#LD-2044",
          fullName = "Marcus Vance",
          mobileNumber = "+1 (415) 555-0199",
          email = "marcus.vance@email.com",
          leadType = "Buyer",
          preferredPropertyType = "Penthouse",
          budgetRange = "$1.5M - $2.5M",
          preferredLocation = "480 Pine St Penthouse",
          requirements = "Penthouse • Private Terrace",
          pipelineStage = "Contacted",
          leadSource = "Website",
          assignedAgent = "Rahul Kumar",
          leadOwner = "Arjun Mehta",
          lastActivityLabel = "Last: ${shortDateOffset(-3)}",
          nextFollowUpLabel = "Next: ${dateOffset(4)}",
          assignedDateLabel = dateOffset(-16),
          createdAt = now - 240000L,
        ),
      )
      dao.insertLead(
        LeadEntity(
          leadCode = "#LD-2043",
          fullName = "David Park",
          mobileNumber = "+1 (415) 555-0162",
          email = "david.park@email.com",
          leadType = "Investor",
          preferredPropertyType = "Villa",
          budgetRange = "$1M - $1.5M",
          preferredLocation = "Whitefield, Bengaluru",
          requirements = "4BHK Villa • Investment Mandate",
          pipelineStage = "Converted",
          leadSource = "Channel Partner",
          assignedAgent = "Priya Nair",
          leadOwner = "Arjun Mehta",
          lastActivityLabel = "Last: ${shortDateOffset(-6)}",
          nextFollowUpLabel = "Completed",
          assignedDateLabel = dateOffset(-21),
          createdAt = now - 300000L,
        ),
      )
      dao.insertLead(
        LeadEntity(
          leadCode = "#LD-2042",
          fullName = "Meera Kapoor",
          mobileNumber = "+91 98208 44120",
          email = "meera.kapoor@email.com",
          leadType = "Buyer",
          preferredPropertyType = "2BHK Apartment",
          budgetRange = "₹1.1 Cr",
          preferredLocation = "Worli, Mumbai",
          requirements = "2BHK Apartment • Sea Facing",
          pipelineStage = "Interested",
          leadSource = "Referral",
          assignedAgent = "Rahul Kumar",
          leadOwner = "Arjun Mehta",
          lastActivityLabel = "Last: ${shortDateOffset(-5)}",
          nextFollowUpLabel = "Next: ${dateOffset(5)}",
          assignedDateLabel = dateOffset(-18),
          createdAt = now - 360000L,
        ),
      )
    }

    var firstPropertyId = 1
    if (dao.getPropertyCount() == 0) {
      val now = System.currentTimeMillis()
      firstPropertyId = dao.insertProperty(
        PropertyEntity(
          propertyCode = "PROP-MUM-1042",
          title = "The Meridian Loft — Unit 14B",
          propertyType = "Apartment",
          listingType = "Sale",
          tagsCsv = "Sea View,Modular Kitchen",
          description = "Spacious west-facing 3 BHK residence in Pali Hill with private sea-view deck, modular kitchen, and 2 covered car parks.",
          address = "14B, Pali Hill Road, Bandra West, Mumbai, Maharashtra 400050",
          city = "Mumbai",
          neighborhood = "Pali Hill, Bandra West, Mumbai",
          bedrooms = "3 BHK",
          bathrooms = "3",
          areaSqFt = "1,850 sq.ft",
          priceDisplay = "₹3,45,00,000",
          priceCrShort = "₹3.45 Cr",
          pricePerSqFt = "₹18,648 / sq.ft",
          floorLabel = "14th of 22 Floors",
          facing = "West (Sea View)",
          furnishing = "Semi-Furnished",
          parkingLabel = "2 Covered • Semi",
          ownershipType = "Freehold (Single Owner)",
          propertySource = "Direct Owner",
          ownerName = "Rajeshwar Kulkarni",
          ownerContact = "+91 98204 51120",
          ownerEmail = "r.kulkarni@meridian.in",
          assignedAgent = "Priya Nair",
          availabilityStatus = "Available",
          verificationStatus = "Pending",
          availabilityWindow = "Immediate",
          createdAt = now,
        ),
      ).toInt()
      dao.insertProperty(
        PropertyEntity(
          propertyCode = "PROP-BLR-1038",
          title = "Oakridge Garden Villa",
          propertyType = "Villa",
          listingType = "Sale",
          tagsCsv = "Garden,Corner Plot",
          description = "Architect-designed 4 BHK villa with private lawn, courtyard lounge, and solar backup.",
          address = "100 Feet Road, Indiranagar, Bengaluru",
          city = "Bengaluru",
          neighborhood = "100 Feet Road, Indiranagar, Bengaluru",
          bedrooms = "4 BHK",
          bathrooms = "4",
          areaSqFt = "3,200 sq.ft",
          priceDisplay = "₹4,80,00,000",
          priceCrShort = "₹4.80 Cr",
          pricePerSqFt = "₹15,000 / sq.ft",
          floorLabel = "G + 1 Villa",
          facing = "East",
          furnishing = "Semi-Furnished",
          parkingLabel = "2 Covered • Semi",
          ownershipType = "Freehold",
          propertySource = "Direct Owner",
          ownerName = "Meenakshi Iyer",
          ownerContact = "+91 98450 61209",
          ownerEmail = "m.iyer@oakridge.in",
          assignedAgent = "Arjun Mehta",
          availabilityStatus = "Available",
          verificationStatus = "Pending",
          availabilityWindow = "Within 30 Days",
          createdAt = now - 60000L,
        ),
      )
      dao.insertProperty(
        PropertyEntity(
          propertyCode = "PROP-MUM-1029",
          title = "Harborview Crest Skyhome",
          propertyType = "Penthouse",
          listingType = "Sale",
          tagsCsv = "Sea View,Private Deck",
          description = "Ultra-luxury 4 BHK skyhome overlooking the Arabian Sea with private plunge terrace.",
          address = "Worli Sea Face, Mumbai",
          city = "Mumbai",
          neighborhood = "Worli Sea Face, Mumbai",
          bedrooms = "4 BHK",
          bathrooms = "4",
          areaSqFt = "3,650 sq.ft",
          priceDisplay = "₹6,25,00,000",
          priceCrShort = "₹6.25 Cr",
          pricePerSqFt = "₹17,123 / sq.ft",
          floorLabel = "31st of 36 Floors",
          facing = "West (Sea View)",
          furnishing = "Fully Furnished",
          parkingLabel = "3 Covered • Full",
          ownershipType = "Freehold",
          propertySource = "Channel Partner",
          ownerName = "S. Singhania",
          ownerContact = "+91 98209 33100",
          ownerEmail = "vikram.s@singhania.in",
          assignedAgent = "Priya Nair",
          availabilityStatus = "Reserved",
          verificationStatus = "Verified",
          verificationPhotoAttached = true,
          availabilityWindow = "Immediate",
          createdAt = now - 120000L,
        ),
      )
      dao.insertProperty(
        PropertyEntity(
          propertyCode = "PROP-GGN-1015",
          title = "Bayview Tower — Suite 902",
          propertyType = "Commercial",
          listingType = "Lease",
          tagsCsv = "Grade-A,Furnished",
          description = "Ready Grade-A corporate office floor with executive cabins, boardroom, and 24x7 HVAC.",
          address = "DLF Cyber Hub, Gurugram",
          city = "Gurugram",
          neighborhood = "DLF Cyber Hub, Gurugram",
          bedrooms = "Grade-A",
          bathrooms = "2",
          areaSqFt = "2,400 sq.ft",
          priceDisplay = "₹2,15,00,000",
          priceCrShort = "₹2.15 Cr",
          pricePerSqFt = "₹8,958 / sq.ft",
          floorLabel = "9th of 18 Floors",
          facing = "North-East",
          furnishing = "Fully Furnished",
          parkingLabel = "4 Reserved • Full",
          ownershipType = "Leasehold",
          propertySource = "Corporate Mandate",
          ownerName = "Kapoor Ent.",
          ownerContact = "+91 98110 54020",
          ownerEmail = "assets@kapoorent.in",
          assignedAgent = "Kavita Rao",
          availabilityStatus = "Rented",
          verificationStatus = "Verified",
          verificationPhotoAttached = true,
          availabilityWindow = "Leased",
          createdAt = now - 180000L,
        ),
      )
    }

    var firstVisitId = 1
    if (dao.getSiteVisitCount() == 0) {
      val now = System.currentTimeMillis()
      firstVisitId = dao.insertSiteVisit(
        SiteVisitEntity(
          visitCode = "VISIT-MUM-409",
          leadId = firstLeadId,
          leadName = "Ananya Sharma",
          leadPhone = "+91 98201 44120",
          buyerEmail = "ananya.sharma@gmail.com",
          propertyId = firstPropertyId,
          propertyTitle = "The Meridian Loft — Unit 14B",
          propertySummary = "Bandra West, Mumbai • 3 BHK",
          propertyLocation = "14B, Pali Hill Road, Bandra West, Mumbai",
          propertyPriceShort = "₹3.45 Cr",
          visitDate = dateOffset(0),
          visitTime = "04:30 PM",
          assignedAgent = "Priya Nair",
          visitType = "In-person",
          meetingLocation = "Tower B Main Lobby",
          reminderPreference = "Enable (SMS & Email 1 hr before)",
          notes = "Buyer requested daylight inspection of west-facing deck.",
          status = "Scheduled",
          createdAt = now,
        ),
      ).toInt()
      dao.insertSiteVisit(
        SiteVisitEntity(
          visitCode = "VISIT-BLR-408",
          leadId = firstLeadId + 1,
          leadName = "Vikram Malhotra",
          leadPhone = "+91 99001 77234",
          buyerEmail = "vikram.malhotra@email.com",
          propertyId = firstPropertyId + 1,
          propertyTitle = "Oakridge Garden Villa",
          propertySummary = "Indiranagar, Bengaluru • 4 BHK",
          propertyLocation = "100 Feet Road, Indiranagar, Bengaluru",
          propertyPriceShort = "₹4.80 Cr",
          visitDate = dateOffset(2),
          visitTime = "11:00 AM",
          assignedAgent = "Arjun Mehta",
          visitType = "In-person",
          meetingLocation = "Villa Gate 2",
          reminderPreference = "Enable (SMS & Email 1 hr before)",
          notes = "",
          status = "Rescheduled",
          createdAt = now - 60000L,
        ),
      )
      dao.insertSiteVisit(
        SiteVisitEntity(
          visitCode = "VISIT-MUM-405",
          leadId = firstLeadId + 2,
          leadName = "Sophia Chen",
          leadPhone = "+91 98192 33019",
          buyerEmail = "sophia.chen@email.com",
          propertyId = firstPropertyId + 2,
          propertyTitle = "Harborview Crest Skyhome",
          propertySummary = "Worli Sea Face, Mumbai • 4 BHK",
          propertyLocation = "Worli Sea Face, Mumbai",
          propertyPriceShort = "₹6.25 Cr",
          visitDate = dateOffset(-11),
          visitTime = "03:00 PM",
          assignedAgent = "Priya Nair",
          visitType = "In-person",
          meetingLocation = "Concierge Desk",
          reminderPreference = "Enable (SMS & Email 1 hr before)",
          notes = "",
          status = "Completed",
          createdAt = now - 120000L,
        ),
      )
      dao.insertSiteVisit(
        SiteVisitEntity(
          visitCode = "VISIT-GGN-401",
          leadId = firstLeadId + 3,
          leadName = "Rohan Deshmukh",
          leadPhone = "+91 98110 88452",
          buyerEmail = "rohan.deshmukh@email.com",
          propertyId = firstPropertyId + 3,
          propertyTitle = "Bayview Tower — Suite 902",
          propertySummary = "DLF Cyber Hub, Gurugram • Commercial",
          propertyLocation = "DLF Cyber Hub, Gurugram",
          propertyPriceShort = "₹2.15 Cr",
          visitDate = dateOffset(-13),
          visitTime = "12:30 PM",
          assignedAgent = "Kavita Rao",
          visitType = "Virtual",
          meetingLocation = "Reception Lobby",
          reminderPreference = "Enable (SMS & Email 1 hr before)",
          notes = "",
          status = "Cancelled",
          cancellationReason = "Schedule Conflict",
          createdAt = now - 180000L,
        ),
      )
    }

    if (dao.getChannelPartnerCount() == 0) {
      dao.insertChannelPartner(
        ChannelPartnerEntity(
          partnerCode = "#CP-1042",
          initials = "RR",
          avatarColorHex = 0xFF1B64C2L,
          fullName = "Raghavendra Rao",
          companyOrTagline = "Apex Estates LLP • BYO Partner",
          partnerType = "BYO Channel Partner",
          role = "Managing Partner • Apex Estates",
          phone = "+91 98204 11290",
          email = "raghav@apexestates.in",
          reraId = "A51800029410",
          city = "Mumbai, MH",
          associatedCompaniesSummary = "Harborview, Crestline",
          joinedDate = dateOffset(-31),
          verificationStatus = "Verified",
          inviteStatus = "Accepted",
        ),
      )
      dao.insertChannelPartner(
        ChannelPartnerEntity(
          partnerCode = "#IA-1088",
          initials = "NI",
          avatarColorHex = 0xFF13345DL,
          fullName = "Nandini Iyer",
          companyOrTagline = "Independent Agent • 3 Companies",
          partnerType = "Independent Agent",
          role = "Luxury Residential • 6 Years Exp",
          phone = "+91 98192 44018",
          email = "nandini.iyer@realty.in",
          reraId = "A51900014822",
          city = "Mumbai, MH",
          associatedCompaniesSummary = "3 Companies",
          joinedDate = dateOffset(-18),
          verificationStatus = "Verified",
          inviteStatus = "Accepted",
        ),
      )
      dao.insertChannelPartner(
        ChannelPartnerEntity(
          partnerCode = "#CP-1104",
          initials = "SK",
          avatarColorHex = 0xFFF3E8D2L,
          fullName = "Siddharth Kulkarni",
          companyOrTagline = "Horizon Brokers • BYO Partner",
          partnerType = "BYO Channel Partner",
          role = "Senior Partner • Horizon Brokers",
          phone = "+91 97650 88214",
          email = "siddharth@horizonbrokers.in",
          reraId = "A51800041209",
          city = "Pune, MH",
          associatedCompaniesSummary = "Harborview Realty",
          joinedDate = dateOffset(-11),
          verificationStatus = "Pending",
          inviteStatus = "Pending",
        ),
      )
      dao.insertChannelPartner(
        ChannelPartnerEntity(
          partnerCode = "#IA-2084",
          initials = "PD",
          avatarColorHex = 0xFFFCE8E6L,
          fullName = "Pooja Deshpande",
          companyOrTagline = "Independent Agent • Pune West",
          partnerType = "Independent Agent",
          role = "Plots & Land • 4 Years Exp",
          phone = "+91 98231 99105",
          email = "pooja.d@agentmail.in",
          reraId = "A52100038841",
          city = "Pune, MH",
          associatedCompaniesSummary = "Harborview Realty",
          joinedDate = dateOffset(-13),
          verificationStatus = "Requires Info",
          inviteStatus = "Pending",
        ),
      )
    }

    if (dao.getIndependentAgentCount() == 0) {
      dao.insertIndependentAgent(
        IndependentAgentEntity(
          agentCode = "#IA-1088",
          initials = "NI",
          avatarColorHex = 0xFF13345DL,
          fullName = "Nandini Iyer",
          serviceAreas = "Worli, Bandra West, BKC",
          experienceLabel = "6 yrs exp",
          specialization = "Luxury Residential",
          availability = "Available",
          verificationStatus = "Verified",
          companiesCount = 3,
          closedDealsCount = 28,
          reraId = "A51900014822",
          phone = "+91 98192 44018",
        ),
      )
      dao.insertIndependentAgent(
        IndependentAgentEntity(
          agentCode = "#IA-1420",
          initials = "RD",
          avatarColorHex = 0xFF1B64C2L,
          fullName = "Rohan Deshmukh",
          serviceAreas = "Pune Hinjewadi",
          experienceLabel = "8 yrs exp",
          specialization = "Commercial Leasing",
          availability = "Available",
          verificationStatus = "Verified",
          companiesCount = 2,
          closedDealsCount = 34,
          reraId = "A52100021904",
          phone = "+91 98220 55102",
        ),
      )
      dao.insertIndependentAgent(
        IndependentAgentEntity(
          agentCode = "#IA-2084",
          initials = "PD",
          avatarColorHex = 0xFFF3E8D2L,
          fullName = "Pooja Deshpande",
          serviceAreas = "Pune West",
          experienceLabel = "4 yrs exp",
          specialization = "Plots & Land",
          availability = "Part-time",
          verificationStatus = "Pending",
          companiesCount = 1,
          closedDealsCount = 11,
          reraId = "A52100038841",
          phone = "+91 98231 99105",
        ),
      )
    }

    if (dao.getInvitationCount() == 0) {
      dao.insertInvitation(
        InvitationEntity(
          recipientName = "Siddharth Kulkarni",
          companyOrRole = "Horizon Brokers • Senior Partner",
          email = "siddharth@horizonbrokers.in",
          phone = "+91 97650 88214",
          partnershipRole = "Senior Partner",
          commissionPercent = "2.0%",
          inviteExpiry = "7 Days",
          assignedProjectScope = "The Meridian Loft, Harborview Crest",
          invitationNote = "Looking forward to collaborating on South Mumbai luxury listings.",
          status = "Pending",
          sentDate = dateOffset(-11),
          statusDateLabel = "Expires: ${dateOffset(-4)}",
          createdAt = System.currentTimeMillis(),
        ),
      )
      dao.insertInvitation(
        InvitationEntity(
          recipientName = "Raghavendra Rao",
          companyOrRole = "Apex Estates LLP • BYO Partner",
          email = "raghav@apexestates.in",
          phone = "+91 98204 11290",
          partnershipRole = "BYO Partner",
          commissionPercent = "2.0%",
          inviteExpiry = "7 Days",
          assignedProjectScope = "Harborview Crest",
          invitationNote = "",
          status = "Accepted",
          sentDate = dateOffset(-33),
          statusDateLabel = "Accepted: ${dateOffset(-31)}",
          createdAt = System.currentTimeMillis() - 10000L,
        ),
      )
      dao.insertInvitation(
        InvitationEntity(
          recipientName = "Karan Malhotra",
          companyOrRole = "Metro Realty • Lead Referral",
          email = "karan@metrorealty.in",
          phone = "+91 98201 33410",
          partnershipRole = "Lead Referral Partner",
          commissionPercent = "1.5%",
          inviteExpiry = "7 Days",
          assignedProjectScope = "All Active Inventory",
          invitationNote = "",
          status = "Rejected",
          sentDate = dateOffset(-21),
          statusDateLabel = "Declined: ${dateOffset(-19)}",
          createdAt = System.currentTimeMillis() - 20000L,
        ),
      )
      dao.insertInvitation(
        InvitationEntity(
          recipientName = "Aarti Menon",
          companyOrRole = "Independent Agent • BKC",
          email = "aarti.menon@realty.in",
          phone = "+91 98111 77420",
          partnershipRole = "Authorized Channel Partner",
          commissionPercent = "2.0%",
          inviteExpiry = "7 Days",
          assignedProjectScope = "BKC Commercial",
          invitationNote = "",
          status = "Expired",
          sentDate = dateOffset(-39),
          statusDateLabel = "Expired: ${dateOffset(-32)}",
          createdAt = System.currentTimeMillis() - 30000L,
        ),
      )
      dao.insertInvitation(
        InvitationEntity(
          recipientName = "Devika Joshi",
          companyOrRole = "Skyline Consultants • BYO Partner",
          email = "devika@skyline.in",
          phone = "+91 98900 12004",
          partnershipRole = "BYO Partner",
          commissionPercent = "2.0%",
          inviteExpiry = "7 Days",
          assignedProjectScope = "Oakridge Villas",
          invitationNote = "",
          status = "Cancelled",
          sentDate = dateOffset(-27),
          statusDateLabel = "Cancelled: ${dateOffset(-25)}",
          createdAt = System.currentTimeMillis() - 40000L,
        ),
      )
    }

    if (dao.getTeamInviteCount() == 0) {
      dao.insertTeamInvite(
        TeamMemberInviteEntity(
          employeeName = "Rohan Kapoor",
          employeeEmail = "rohan@harborviewrealty.in",
          department = "Sales",
          role = "Senior Advisor",
          reportingManager = "Arjun Mehta",
          status = "Pending",
        ),
      )
      dao.insertTeamInvite(
        TeamMemberInviteEntity(
          employeeName = "Priya Deshmukh",
          employeeEmail = "priya@harborviewrealty.in",
          department = "Leasing",
          role = "Leasing Specialist",
          reportingManager = "Arjun Mehta",
          status = "Accepted",
        ),
      )
      dao.insertTeamInvite(
        TeamMemberInviteEntity(
          employeeName = "Karan Verma",
          employeeEmail = "karan@harborviewrealty.in",
          department = "Operations",
          role = "Operations Coordinator",
          reportingManager = "Elena Rostova",
          status = "Expired",
        ),
      )
      dao.insertTeamInvite(
        TeamMemberInviteEntity(
          employeeName = "Meera Iyer",
          employeeEmail = "meera@harborviewrealty.in",
          department = "Marketing",
          role = "Growth Lead",
          reportingManager = "Arjun Mehta",
          status = "Rejected",
        ),
      )
    }

    if (dao.getVerificationDocumentCount() == 0) {
      dao.insertVerificationDocument(
        VerificationDocumentEntity(
          partnerCode = "#IA-2084",
          docTitle = "MahaRERA Certificate",
          docMeta = "A52100038841 • PDF (1.4 MB)",
          docStatus = "Clear",
        ),
      )
      dao.insertVerificationDocument(
        VerificationDocumentEntity(
          partnerCode = "#IA-2084",
          docTitle = "PAN & Aadhaar KYC",
          docMeta = "ABCDE1234F • JPG (820 KB)",
          docStatus = "Clear",
        ),
      )
      dao.insertVerificationDocument(
        VerificationDocumentEntity(
          partnerCode = "#IA-2084",
          docTitle = "GSTIN Registration",
          docMeta = "Blurry scan • Re-upload requested",
          docStatus = "Review",
        ),
      )
    }

    if (dao.getLeadActivityCount() == 0) {
      val now = System.currentTimeMillis()
      dao.insertLeadActivity(
        LeadActivityEntity(
          leadId = firstLeadId,
          category = "Site Visits",
          title = "Site Visit Scheduled",
          description = "Tour booked for The Meridian Loft 12A on ${dateOffset(1)} at 11:00 AM with Rahul Kumar.",
          actor = "Rahul Kumar",
          timeLabel = dateTimeOffset(-9, "10:15 AM"),
          createdAt = now,
        ),
      )
      dao.insertLeadActivity(
        LeadActivityEntity(
          leadId = firstLeadId,
          category = "Calls",
          title = "Outbound Call (6m 14s)",
          description = "Discussed 3BHK layout options, floor rise charges, and covered parking.",
          actor = "Rahul Kumar",
          timeLabel = dateTimeOffset(-10, "3:40 PM"),
          createdAt = now - 10000L,
        ),
      )
      dao.insertLeadActivity(
        LeadActivityEntity(
          leadId = firstLeadId,
          category = "Meetings",
          title = "Discovery Meeting",
          description = "Met with Ananya and family at Bandra experience center.",
          actor = "Rahul Kumar",
          timeLabel = dateTimeOffset(-12, "11:00 AM"),
          createdAt = now - 20000L,
        ),
      )
      dao.insertLeadActivity(
        LeadActivityEntity(
          leadId = firstLeadId,
          category = "Notes",
          title = "Note Added • Rahul Kumar",
          description = "Prefers east-facing higher floor; HDFC home loan pre-approved for ₹1.6 Cr.",
          actor = "Rahul Kumar",
          timeLabel = dateTimeOffset(-12, "12:15 PM"),
          createdAt = now - 30000L,
        ),
      )
      dao.insertLeadActivity(
        LeadActivityEntity(
          leadId = firstLeadId,
          category = "Follow-ups",
          title = "Follow-up Scheduled",
          description = "Follow-up call scheduled for ${dateOffset(2)} at 11:30 AM (15m reminder set).",
          actor = "Rahul Kumar",
          timeLabel = dateTimeOffset(-13, "5:00 PM"),
          createdAt = now - 40000L,
        ),
      )
      dao.insertLeadActivity(
        LeadActivityEntity(
          leadId = firstLeadId,
          category = "Status",
          title = "Status Changed",
          description = "Moved from Contacted to Qualified by Rahul Kumar.",
          actor = "Rahul Kumar",
          timeLabel = dateTimeOffset(-13, "4:45 PM"),
          createdAt = now - 50000L,
        ),
      )
      dao.insertLeadActivity(
        LeadActivityEntity(
          leadId = firstLeadId,
          category = "Assignments",
          title = "Lead Reassigned",
          description = "Reassigned from Priya Nair to Rahul Kumar by Arjun Mehta.",
          actor = "Arjun Mehta",
          timeLabel = dateTimeOffset(-14, "2:10 PM"),
          createdAt = now - 60000L,
        ),
      )
      dao.insertLeadActivity(
        LeadActivityEntity(
          leadId = firstLeadId,
          category = "Status",
          title = "Lead Created",
          description = "Captured via Website inquiry and assigned to Priya Nair.",
          actor = "System",
          timeLabel = dateTimeOffset(-17, "9:30 AM"),
          createdAt = now - 70000L,
        ),
      )
    }

    if (dao.getFollowUpCount() == 0) {
      val now = System.currentTimeMillis()
      dao.insertFollowUp(
        FollowUpEntity(
          leadId = firstLeadId + 3,
          leadName = "Rohan Deshmukh",
          leadCode = "#LD-2045",
          followUpType = "Phone Call",
          dateLabel = dateOffset(-1),
          timeLabel = "5:00 PM",
          reminderLabel = "15m before",
          notes = "Send Koregaon Park 2BHK pricing sheet and schedule site visit.",
          status = "Overdue",
          overdueLabel = "(1d overdue)",
          createdAt = now,
        ),
      )
      dao.insertFollowUp(
        FollowUpEntity(
          leadId = firstLeadId,
          leadName = "Ananya Sharma",
          leadCode = "#LD-2048",
          followUpType = "Phone Call",
          dateLabel = dateOffset(2),
          timeLabel = "11:30 AM",
          reminderLabel = "15m before",
          notes = "Confirm Meridian Loft 12A floor plan and financing options.",
          status = "Upcoming",
          createdAt = now - 10000L,
        ),
      )
      dao.insertFollowUp(
        FollowUpEntity(
          leadId = firstLeadId + 1,
          leadName = "Vikram Malhotra",
          leadCode = "#LD-2047",
          followUpType = "Site Visit Confirmation",
          dateLabel = dateOffset(3),
          timeLabel = "4:00 PM",
          reminderLabel = "1h before",
          notes = "Share gate pass and Oakridge Villas 4B brochure ahead of tour.",
          status = "Upcoming",
          createdAt = now - 20000L,
        ),
      )
      dao.insertFollowUp(
        FollowUpEntity(
          leadId = firstLeadId + 2,
          leadName = "Sophia Chen",
          leadCode = "#LD-2046",
          followUpType = "In-Person Meeting",
          dateLabel = dateOffset(-1),
          timeLabel = "2:30 PM",
          reminderLabel = "30m before",
          notes = "Reviewed Harborview Crest 8C payment schedule.",
          status = "Completed",
          createdAt = now - 30000L,
        ),
      )
    }

    if (dao.getLeadAssignmentHistoryCount() == 0) {
      val now = System.currentTimeMillis()
      dao.insertLeadAssignmentHistory(
        LeadAssignmentHistoryEntity(
          leadId = firstLeadId,
          previousAssignee = "Priya Nair",
          currentAssignee = "Rahul Kumar",
          reason = "Reassigned by Arjun Mehta • Bandra West luxury specialist.",
          assignedBy = "Arjun Mehta",
          dateLabel = dateOffset(-14),
          createdAt = now,
        ),
      )
      dao.insertLeadAssignmentHistory(
        LeadAssignmentHistoryEntity(
          leadId = firstLeadId,
          previousAssignee = "Initial Assignment",
          currentAssignee = "Priya Nair",
          reason = "Auto-routed from Website inquiry form.",
          assignedBy = "System",
          dateLabel = dateOffset(-17),
          createdAt = now - 10000L,
        ),
      )
    }

    var firstBuyerId = 1
    if (dao.getBuyerCount() == 0) {
      val now = System.currentTimeMillis()
      firstBuyerId = dao.insertBuyer(
        BuyerEntity(
          buyerCode = "#BY-4091",
          fullName = "Ananya Sharma",
          phone = "+91 98201 55410",
          email = "ananya.sharma@mail.in",
          propertyType = "3 BHK Apartment",
          preferredLocations = "Bandra West, Khar",
          budgetMin = "₹2.8 Cr",
          budgetMax = "₹3.5 Cr",
          requirementSummary = "3 BHK Apartment (1,650+ sq ft)",
          assignedAgent = "Rahul Kumar",
          status = "Active",
          notes = "Prefers higher floor with 2 covered parking slots.",
          interestedPropertyTitle = "The Meridian Loft 12A",
          interestedPropertyMeta = "Bandra West • ₹3.25 Cr",
          interestedPropertyStatus = "Shortlisted • Visit Completed",
          createdAt = now,
        ),
      ).toInt()
      dao.insertBuyer(
        BuyerEntity(
          buyerCode = "#BY-4092",
          fullName = "Kabir Malhotra",
          phone = "+91 98190 77321",
          email = "kabir.m@ventures.in",
          propertyType = "Villa",
          preferredLocations = "Worli Sea Face, Mumbai",
          budgetMin = "₹8.0 Cr",
          budgetMax = "₹11.5 Cr",
          requirementSummary = "4 BHK Sea-Facing Villa",
          assignedAgent = "Priya Nair",
          status = "Active",
          notes = "Requires private garden and staff quarters.",
          interestedPropertyTitle = "Oakridge Villas Unit 4B",
          interestedPropertyMeta = "Worli Sea Face • ₹9.50 Cr",
          interestedPropertyStatus = "Site Visit Scheduled",
          createdAt = now - 10000L,
        ),
      )
      dao.insertBuyer(
        BuyerEntity(
          buyerCode = "#BY-4093",
          fullName = "Meera Krishnan",
          phone = "+91 98450 22198",
          email = "meera.k@corp.in",
          propertyType = "Commercial",
          preferredLocations = "BKC, Mumbai",
          budgetMin = "₹5.0 Cr",
          budgetMax = "₹6.5 Cr",
          requirementSummary = "Grade-A Office Floor (2,800 sq ft)",
          assignedAgent = "Rahul Kumar",
          status = "Inactive",
          notes = "Mandate paused pending the next-quarter budget approval.",
          interestedPropertyTitle = "Bayview Commercial Suite",
          interestedPropertyMeta = "BKC • ₹5.80 Cr",
          interestedPropertyStatus = "On Hold",
          createdAt = now - 20000L,
        ),
      )
    }

    var firstSellerId = 1
    if (dao.getSellerCount() == 0) {
      val now = System.currentTimeMillis()
      firstSellerId = dao.insertSeller(
        SellerEntity(
          sellerCode = "#SL-3028",
          fullName = "Vikram Singhania",
          phone = "+91 98209 33100",
          email = "vikram.s@singhania.in",
          city = "Mumbai, MH",
          category = "Residential",
          listedPropertiesCount = 2,
          inquiriesCount = 14,
          assignedAgent = "Rahul Kumar",
          verificationStatus = "Verified",
          mandateNotes = "Exclusive 90-day mandate for The Meridian Loft 12A.",
          createdAt = now,
        ),
      ).toInt()
      dao.insertSeller(
        SellerEntity(
          sellerCode = "#SL-3029",
          fullName = "Crestline Holdings",
          phone = "+91 22 4091 8800",
          email = "assets@crestline.in",
          city = "Mumbai, MH",
          category = "Commercial",
          listedPropertiesCount = 4,
          inquiriesCount = 22,
          assignedAgent = "Priya Nair",
          verificationStatus = "Verified",
          mandateNotes = "Corporate commercial portfolio across BKC and Lower Parel.",
          createdAt = now - 10000L,
        ),
      )
    }

    if (dao.getCommunicationRecordCount() == 0) {
      val now = System.currentTimeMillis()
      dao.insertCommunicationRecord(
        CommunicationRecordEntity(
          entityType = "Buyer",
          entityId = firstBuyerId,
          commType = "Phone Call",
          dateLabel = dateTimeOffset(-1, "4:15 PM"),
          summary = "Confirmed ₹3.15 Cr offer interest for The Meridian Loft 12A.",
          loggedBy = "Rahul Kumar",
          nextFollowUpHint = "Next follow-up: ${dateOffset(2)}",
          createdAt = now,
        ),
      )
      dao.insertCommunicationRecord(
        CommunicationRecordEntity(
          entityType = "Buyer",
          entityId = firstBuyerId,
          commType = "Meeting",
          dateLabel = dateTimeOffset(-2, "11:00 AM"),
          summary = "On-site walkthrough at Bandra West with family.",
          loggedBy = "Rahul Kumar",
          createdAt = now - 10000L,
        ),
      )
      dao.insertCommunicationRecord(
        CommunicationRecordEntity(
          entityType = "Buyer",
          entityId = firstBuyerId,
          commType = "Email",
          dateLabel = dateTimeOffset(-4, "2:30 PM"),
          summary = "Sent RERA brochure, floor plan, and payment schedule PDF.",
          loggedBy = "Rahul Kumar",
          createdAt = now - 20000L,
        ),
      )
      dao.insertCommunicationRecord(
        CommunicationRecordEntity(
          entityType = "Seller",
          entityId = firstSellerId,
          commType = "Phone Call",
          dateLabel = dateTimeOffset(-1, "5:45 PM"),
          summary = "Offer Review Call: Discussed ₹3.15 Cr offer from Ananya Sharma.",
          loggedBy = "Rahul Kumar",
          nextFollowUpHint = "Counter-offer review: ${dateOffset(1)}",
          createdAt = now - 5000L,
        ),
      )
    }

    if (dao.getCompanyRelationshipCount() == 0) {
      dao.insertCompanyRelationship(
        CompanyRelationshipEntity(
          partnerCode = "#IA-1088",
          companyName = "Harborview Realty",
          roleTierLabel = "Senior Channel Partner • 2.0% Tier",
          permissionsSummary = "Submit Leads, View Assigned Properties",
          joinedDate = dateOffset(-31),
          leadsReferredCount = 14,
          status = "Active",
          historyMeta = "Invited by Arjun Mehta",
          historyDateLabel = dateOffset(-31),
        ),
      )
      dao.insertCompanyRelationship(
        CompanyRelationshipEntity(
          partnerCode = "#IA-1088",
          companyName = "Crestline Advisors",
          roleTierLabel = "Authorized Partner • 1.5% Tier",
          permissionsSummary = "Submit Leads Only (Isolated)",
          joinedDate = dateOffset(-76),
          leadsReferredCount = 8,
          status = "Active",
          historyMeta = "Accepted partner terms",
          historyDateLabel = dateOffset(-76),
        ),
      )
      dao.insertCompanyRelationship(
        CompanyRelationshipEntity(
          partnerCode = "#IA-1088",
          companyName = "Metro Realty",
          roleTierLabel = "Lead Referral Partner",
          permissionsSummary = "Submit Leads Only",
          joinedDate = dateOffset(-61),
          leadsReferredCount = 0,
          status = "Rejected",
          historyMeta = "Commission terms declined",
          historyDateLabel = dateOffset(-61),
        ),
      )
      dao.insertCompanyRelationship(
        CompanyRelationshipEntity(
          partnerCode = "#IA-1088",
          companyName = "Apex Urban",
          roleTierLabel = "Authorized Partner",
          permissionsSummary = "Submit Leads Only",
          joinedDate = dateOffset(-108),
          leadsReferredCount = 5,
          status = "Terminated",
          historyMeta = "Ended by mutual agreement",
          historyDateLabel = dateOffset(-108),
        ),
      )
    }

    if (dao.getPropertyDocumentCount() == 0) {
      dao.insertPropertyDocument(
        PropertyDocumentEntity(
          propertyId = firstPropertyId,
          title = "Title Deed & Encumbrance",
          fileName = "Title_Deed_Unit14B.pdf",
          status = "Pending",
          photoAttached = false,
        ),
      )
      dao.insertPropertyDocument(
        PropertyDocumentEntity(
          propertyId = firstPropertyId,
          title = "RERA Registration",
          fileName = "MAHARERA_PR1042.pdf",
          status = "Pending",
          photoAttached = false,
        ),
      )
      dao.insertPropertyDocument(
        PropertyDocumentEntity(
          propertyId = firstPropertyId,
          title = "Sanctioned Floor Plan",
          fileName = "BMC_Plan_Unit14B.pdf",
          status = "Pending",
          photoAttached = false,
        ),
      )
      dao.insertPropertyDocument(
        PropertyDocumentEntity(
          propertyId = firstPropertyId,
          title = "Owner Identity (PAN / Aadhaar)",
          fileName = "Owner_KYC_Kulkarni.pdf",
          status = "Pending",
          photoAttached = false,
        ),
      )
    }

    if (dao.getPropertyActivityCount() == 0) {
      val now = System.currentTimeMillis()
      dao.insertPropertyActivity(
        PropertyActivityEntity(
          propertyId = firstPropertyId,
          title = "Title Deed & RERA Verified",
          subtitle = "Compliance Team • ${dateTimeOffset(-10, "11:20 AM")}",
          dotColorType = "green",
          createdAt = now,
        ),
      )
      dao.insertPropertyActivity(
        PropertyActivityEntity(
          propertyId = firstPropertyId,
          title = "Asking Price Updated to ₹3.45 Cr",
          subtitle = "Priya Nair (from ₹3.55 Cr) • ${dateTimeOffset(-12, "4:15 PM")}",
          dotColorType = "blue",
          createdAt = now - 10000L,
        ),
      )
      dao.insertPropertyActivity(
        PropertyActivityEntity(
          propertyId = firstPropertyId,
          title = "Property Listed in Inventory",
          subtitle = "Priya Nair • ${dateTimeOffset(-17, "10:05 AM")}",
          dotColorType = "gray",
          createdAt = now - 20000L,
        ),
      )
    }

    if (dao.getVisitFollowUpCount() == 0) {
      val now = System.currentTimeMillis()
      dao.insertVisitFollowUp(
        VisitFollowUpEntity(
          visitId = firstVisitId,
          title = "Send RERA & Parking Allotment Copy",
          dateLabel = dateOffset(1),
          timeLabel = "11:00 AM",
          assignedEmployee = "Priya Nair",
          notes = "Share RERA registration and covered basement slot allocation.",
          status = "Pending",
          createdAt = now,
        ),
      )
      dao.insertVisitFollowUp(
        VisitFollowUpEntity(
          visitId = firstVisitId,
          title = "Confirm Visit Attendance with Buyer",
          dateLabel = dateOffset(-1),
          timeLabel = "05:00 PM",
          assignedEmployee = "Priya Nair",
          notes = "Confirmed 4:30 PM arrival at Tower B lobby.",
          status = "Completed",
          createdAt = now - 10000L,
        ),
      )
    }

    var firstTxnId = 1
    if (dao.getTransactionCount() == 0) {
      val now = System.currentTimeMillis()
      firstTxnId = dao.insertTransaction(
        TransactionEntity(
          txnCode = "TXN-MUM-901",
          dateLabel = dateOffset(-1),
          propertyId = firstPropertyId,
          propertyTitle = "The Meridian Loft — Unit 14B",
          propertyLocation = "Bandra West, Mumbai",
          buyerName = "Ananya Sharma",
          buyerPhone = "+91 98201 44120",
          sellerName = "Rajeshwar Kulkarni",
          sellerPhone = "+91 98204 51120",
          assignedEmployee = "Priya Nair (Senior RM)",
          channelPartner = "Apex Realty (CP-104)",
          dealAttribution = "Co-brokered (Employee + Partner)",
          amountFull = "₹3,45,00,000",
          amountShort = "₹3.45 Cr",
          dealStage = "Documentation",
          commissionRate = "[__ % — Pending Policy]",
          totalCommission = "[₹ Placeholder — TBD]",
          commissionTerms = "[Per Confirmed Agreement]",
          approvalStatus = "Pending Approval",
          payoutStatus = "Pending Payout",
          employeeShareLabel = "[__ % — Placeholder]",
          employeeAmountLabel = "[₹ TBD]",
          partnerShareLabel = "[__ % — Placeholder]",
          partnerAmountLabel = "[₹ TBD]",
          notes = "Token agreement signed. Sale deed registration scheduled next week.",
          createdAt = now,
        ),
      ).toInt()
      dao.insertTransaction(
        TransactionEntity(
          txnCode = "TXN-MUM-884",
          dateLabel = dateOffset(-4),
          propertyId = firstPropertyId + 2,
          propertyTitle = "Harborview Crest Skyhome",
          propertyLocation = "Worli Sea Face, Mumbai",
          buyerName = "Sophia Chen",
          buyerPhone = "+91 98192 33019",
          sellerName = "S. Singhania",
          sellerPhone = "+91 98209 33100",
          assignedEmployee = "Priya Nair",
          channelPartner = "Direct Deal",
          dealAttribution = "Direct Employee Closure",
          amountFull = "₹6,25,00,000",
          amountShort = "₹6.25 Cr",
          dealStage = "Deal Closed",
          commissionRate = "2.0%",
          totalCommission = "₹12,50,000",
          commissionTerms = "Standard Brokerage Agreement",
          approvalStatus = "Approved",
          payoutStatus = "Paid",
          employeeShareLabel = "Employee Share: 1.5%",
          employeeAmountLabel = "₹9,37,500",
          partnerShareLabel = "Partner Share: 0.5%",
          partnerAmountLabel = "₹3,12,500",
          notes = "Full registration completed and brokerage disbursed.",
          createdAt = now - 10000L,
        ),
      )
      dao.insertTransaction(
        TransactionEntity(
          txnCode = "TXN-BLR-872",
          dateLabel = dateOffset(-6),
          propertyId = firstPropertyId + 1,
          propertyTitle = "Oakridge Garden Villa",
          propertyLocation = "Indiranagar, Bengaluru",
          buyerName = "Vikram Malhotra",
          buyerPhone = "+91 99001 77234",
          sellerName = "Meenakshi Iyer",
          sellerPhone = "+91 98450 61209",
          assignedEmployee = "Arjun Mehta",
          channelPartner = "Crestline Partners",
          dealAttribution = "Co-brokered (Employee + Partner)",
          amountFull = "₹4,80,00,000",
          amountShort = "₹4.80 Cr",
          dealStage = "Negotiation",
          approvalStatus = "Pending Approval",
          payoutStatus = "Pending Payout",
          notes = "Final counter-offer under review.",
          createdAt = now - 20000L,
        ),
      )
      dao.insertTransaction(
        TransactionEntity(
          txnCode = "TXN-GGN-851",
          dateLabel = dateOffset(-9),
          propertyId = firstPropertyId + 3,
          propertyTitle = "Bayview Tower — Suite 902",
          propertyLocation = "DLF Cyber Hub, Gurugram",
          buyerName = "Rohan Deshmukh",
          buyerPhone = "+91 98110 88452",
          sellerName = "Kapoor Ent.",
          sellerPhone = "+91 98110 54020",
          assignedEmployee = "Kavita Rao",
          channelPartner = "Direct Deal",
          dealAttribution = "Direct Employee",
          amountFull = "₹2,15,00,000",
          amountShort = "₹2.15 Cr",
          dealStage = "Deal Cancelled",
          approvalStatus = "Rejected",
          payoutStatus = "Cancelled",
          notes = "Buyer opted for alternative lease structure.",
          createdAt = now - 30000L,
        ),
      )
    }

    if (dao.getTransactionTimelineCount() == 0) {
      val now = System.currentTimeMillis()
      dao.insertTransactionTimeline(
        TransactionTimelineEntity(
          transactionId = firstTxnId,
          title = "Documentation Stage",
          subtitle = "${dateOffset(-10)} • Sale deed draft under review",
          dotColorType = "amber",
          createdAt = now,
        ),
      )
      dao.insertTransactionTimeline(
        TransactionTimelineEntity(
          transactionId = firstTxnId,
          title = "Agreement & Token Received",
          subtitle = "${dateOffset(-14)} • Priya Nair",
          dotColorType = "green",
          createdAt = now - 10000L,
        ),
      )
      dao.insertTransactionTimeline(
        TransactionTimelineEntity(
          transactionId = firstTxnId,
          title = "Negotiation & Initial Discussion",
          subtitle = "${dateOffset(-18)} • Ananya Sharma",
          dotColorType = "blue",
          createdAt = now - 20000L,
        ),
      )
    }

    if (dao.getCommissionApprovalHistoryCount() == 0) {
      val now = System.currentTimeMillis()
      dao.insertCommissionApprovalHistory(
        CommissionApprovalHistoryEntity(
          transactionId = firstTxnId,
          requestCode = "REQ-COM-412",
          title = "Submitted for Finance Approval",
          subtitle = "Priya Nair • ${dateTimeOffset(-10, "6:10 PM")}",
          dotColorType = "amber",
          createdAt = now,
        ),
      )
    }

    if (dao.getCommissionPayoutCount() == 0) {
      val now = System.currentTimeMillis()
      dao.insertCommissionPayout(
        CommissionPayoutEntity(
          transactionId = firstTxnId + 1,
          txnCode = "TXN-MUM-884",
          propertyShort = "Harborview Crest",
          recipientLabel = "Priya Nair (Employee)",
          amountLabel = "[₹ Placeholder — Confirmed]",
          payoutDate = dateOffset(-11),
          paymentReference = "UTR-HDFC-992014",
          status = "Paid",
          createdAt = now,
        ),
      )
      dao.insertCommissionPayout(
        CommissionPayoutEntity(
          transactionId = firstTxnId,
          txnCode = "TXN-MUM-901",
          propertyShort = "Meridian Loft 14B",
          recipientLabel = "Apex Realty (Channel Partner)",
          amountLabel = "[₹ Placeholder — TBD]",
          payoutDate = "Awaiting Approval",
          paymentReference = "—",
          status = "Pending",
          createdAt = now - 10000L,
        ),
      )
    }

    if (dao.getNotificationCount() == 0) {
      val now = System.currentTimeMillis()
      dao.insertNotification(
        NotificationEntity(
          category = "Lead Assignment",
          title = "New Lead Assigned: Ananya Sharma",
          summary = "3 BHK requirement in Bandra West • Assigned to Priya Nair",
          detailBody = "New buyer inquiry #LD-2048 for 3 BHK requirement in Bandra West has been assigned to Priya Nair for immediate qualification and follow-up.",
          timeLabel = dateTimeOffset(-9, "4:15 PM"),
          isRead = false,
          relatedTransactionCode = "—",
          relatedPropertyTitle = "The Meridian Loft — 14B",
          relatedLeadBuyer = "Ananya Sharma",
          assignedEmployee = "Priya Nair",
          targetRoute = "lead_details",
          createdAt = now,
        ),
      )
      dao.insertNotification(
        NotificationEntity(
          category = "Commission Approval",
          title = "Commission Approval Pending: TXN-MUM-901",
          summary = "Meridian Loft Unit 14B • Awaiting Finance sign-off",
          detailBody = "Priya Nair has submitted the commission approval request for The Meridian Loft — Unit 14B (Deal Value ₹3.45 Cr) with co-brokerage attribution to Apex Realty.",
          timeLabel = dateTimeOffset(-9, "2:30 PM"),
          isRead = false,
          relatedTransactionCode = "TXN-MUM-901",
          relatedPropertyTitle = "The Meridian Loft — 14B",
          relatedLeadBuyer = "Ananya Sharma",
          assignedEmployee = "Priya Nair",
          targetRoute = "commission_approval",
          createdAt = now - 10000L,
        ),
      )
      dao.insertNotification(
        NotificationEntity(
          category = "Site Visit Reminder",
          title = "Upcoming Site Visit: ${dateOffset(0)} at 04:30 PM",
          summary = "The Meridian Loft • Buyer: Ananya Sharma",
          detailBody = "Reminder for scheduled in-person tour VISIT-MUM-409 at Tower B Main Lobby for The Meridian Loft — Unit 14B.",
          timeLabel = dateTimeOffset(-9, "11:00 AM"),
          isRead = false,
          relatedTransactionCode = "VISIT-MUM-409",
          relatedPropertyTitle = "The Meridian Loft — 14B",
          relatedLeadBuyer = "Ananya Sharma",
          assignedEmployee = "Priya Nair",
          targetRoute = "site_visit_details",
          createdAt = now - 20000L,
        ),
      )
      dao.insertNotification(
        NotificationEntity(
          category = "Follow-up Reminder",
          title = "Follow-up Due: Vikram Malhotra",
          summary = "Share revised Oakridge Garden Villa floor plan",
          detailBody = "Scheduled follow-up call and brochure share due for buyer Vikram Malhotra regarding Oakridge Garden Villa.",
          timeLabel = dateTimeOffset(-10, "5:45 PM"),
          isRead = false,
          relatedTransactionCode = "#LD-2047",
          relatedPropertyTitle = "Oakridge Garden Villa",
          relatedLeadBuyer = "Vikram Malhotra",
          assignedEmployee = "Sara Lin",
          targetRoute = "follow_up_management",
          createdAt = now - 30000L,
        ),
      )
      dao.insertNotification(
        NotificationEntity(
          category = "Transaction Update",
          title = "Deal Stage Moved to Documentation",
          summary = "TXN-MUM-901 • The Meridian Loft — Unit 14B",
          detailBody = "Transaction TXN-MUM-901 for The Meridian Loft — Unit 14B has progressed to Documentation stage with sale deed draft under review.",
          timeLabel = dateTimeOffset(-10, "3:20 PM"),
          isRead = true,
          relatedTransactionCode = "TXN-MUM-901",
          relatedPropertyTitle = "The Meridian Loft — 14B",
          relatedLeadBuyer = "Ananya Sharma",
          assignedEmployee = "Priya Nair",
          targetRoute = "transaction_details",
          createdAt = now - 40000L,
        ),
      )
      dao.insertNotification(
        NotificationEntity(
          category = "Invitation",
          title = "Channel Partner Invitation Accepted",
          summary = "Apex Realty joined Crestline Realty Group workspace",
          detailBody = "Apex Realty has accepted the channel partner collaboration invitation and is now active for co-brokered inventory.",
          timeLabel = dateTimeOffset(-11, "10:15 AM"),
          isRead = true,
          relatedTransactionCode = "CP-104",
          relatedPropertyTitle = "Harborview Crest",
          relatedLeadBuyer = "Apex Realty",
          assignedEmployee = "Arjun Mehta",
          targetRoute = "invitation_status",
          createdAt = now - 50000L,
        ),
      )
    }
  }

  suspend fun saveLead(lead: LeadEntity) {
    dao.insertLead(syncLeadToRemote(lead))
  }

  suspend fun updateLead(lead: LeadEntity) {
    dao.updateLead(syncLeadToRemote(lead))
  }

  private suspend fun syncLeadToRemote(lead: LeadEntity): LeadEntity {
    val client = apiClient ?: return lead
    val externalId = lead.remoteId.ifBlank { "local-${lead.id}" }
    val syncedLead = lead.copy(remoteId = externalId)
    client.saveProfile(requireAccessToken(), "lead", externalId, JSONObject().apply {
      put("lead_code", lead.leadCode)
      put("full_name", lead.fullName)
      put("mobile_number", lead.mobileNumber)
      put("email", lead.email)
      put("lead_type", lead.leadType)
      put("preferred_property_type", lead.preferredPropertyType)
      put("budget_range", lead.budgetRange)
      put("preferred_location", lead.preferredLocation)
      put("pipeline_stage", lead.pipelineStage)
      put("lead_source", lead.leadSource)
      put("assigned_agent", lead.assignedAgent)
      put("notes", lead.notes)
      put("created_at", lead.createdAt)
      put("requirements", lead.requirements)
      put("lead_owner", lead.leadOwner)
      put("is_overdue", lead.isOverdue)
      put("last_activity_label", lead.lastActivityLabel)
      put("next_follow_up_label", lead.nextFollowUpLabel)
    })
    return syncedLead
  }

  suspend fun addLeadActivity(activity: LeadActivityEntity) {
    dao.insertLeadActivity(activity)
  }

  suspend fun addFollowUp(followUp: FollowUpEntity) {
    saveRemoteRecord(
      "follow_up",
      followUpExternalId(followUp),
      followUpPayload(followUp),
    )
    dao.insertFollowUp(followUp)
  }

  suspend fun updateFollowUp(followUp: FollowUpEntity) {
    saveRemoteRecord(
      "follow_up",
      followUpExternalId(followUp),
      followUpPayload(followUp),
    )
    dao.updateFollowUp(followUp)
  }

  private fun followUpExternalId(followUp: FollowUpEntity): String =
    "${followUp.leadCode}:${followUp.createdAt}"

  private fun followUpPayload(followUp: FollowUpEntity): JSONObject = JSONObject().apply {
    put("lead_code", followUp.leadCode)
    put("lead_name", followUp.leadName)
    put("follow_up_type", followUp.followUpType)
    put("date_label", followUp.dateLabel)
    put("time_label", followUp.timeLabel)
    put("reminder_label", followUp.reminderLabel)
    put("notes", followUp.notes)
    put("status", followUp.status)
    put("overdue_label", followUp.overdueLabel)
    put("created_at", followUp.createdAt)
  }

  suspend fun addLeadAssignmentHistory(entry: LeadAssignmentHistoryEntity) {
    dao.insertLeadAssignmentHistory(entry)
  }

  suspend fun saveBuyer(buyer: BuyerEntity): Int {
    return dao.insertBuyer(syncBuyerToRemote(buyer)).toInt()
  }

  suspend fun updateBuyer(buyer: BuyerEntity) {
    dao.updateBuyer(syncBuyerToRemote(buyer))
  }

  suspend fun saveSeller(seller: SellerEntity): Int {
    return dao.insertSeller(syncSellerToRemote(seller)).toInt()
  }

  suspend fun updateSeller(seller: SellerEntity) {
    dao.updateSeller(syncSellerToRemote(seller))
  }

  suspend fun addCommunicationRecord(record: CommunicationRecordEntity) {
    dao.insertCommunicationRecord(record)
  }

  suspend fun updateCompanyRelationship(relationship: CompanyRelationshipEntity) {
    dao.updateCompanyRelationship(relationship)
  }

  suspend fun saveProperty(property: PropertyEntity) {
    dao.insertProperty(syncPropertyToRemote(property))
  }

  suspend fun updateProperty(property: PropertyEntity) {
    dao.updateProperty(syncPropertyToRemote(property))
  }

  private suspend fun syncPropertyToRemote(property: PropertyEntity): PropertyEntity {
    val client = apiClient ?: return property
    val token = requireAccessToken()
    val externalId = property.remoteId.ifBlank { "local-${property.id}" }
    val photoUris = property.photoUrisCsv.split(",").map { it.trim() }.filter(String::isNotBlank)
    val photoUrls = photoUris.map { uri ->
      val scheme = Uri.parse(uri).scheme
      if (scheme == "http" || scheme == "https") {
        uri
      } else {
        client.uploadImage(token, uri, "property_image", "property", externalId).getString("url")
      }
    }
    val syncedProperty = property.copy(
      remoteId = externalId,
      photoUrisCsv = photoUrls.joinToString(","),
    )
    client.saveProfile(token, "property", externalId, propertyProfilePayload(syncedProperty))
    return syncedProperty
  }

  private fun propertyProfilePayload(property: PropertyEntity): JSONObject = JSONObject().apply {
    put("title", property.title)
    put("property_type", property.propertyType)
    put("listing_type", property.listingType)
    put("tags", org.json.JSONArray(property.tagsCsv.split(",").map(String::trim).filter(String::isNotBlank)))
    put("description", property.description)
    put("address", property.address)
    put("city", property.city)
    put("neighborhood", property.neighborhood)
    put("bedrooms", property.bedrooms)
    put("bathrooms", property.bathrooms)
    put("area_sq_ft", property.areaSqFt)
    put("photo_uris", org.json.JSONArray(property.photoUrisCsv.split(",").filter(String::isNotBlank)))
    put("price_display", property.priceDisplay)
    put("availability_status", property.availabilityStatus)
    put("owner_name", property.ownerName)
    put("owner_contact", property.ownerContact)
    put("owner_email", property.ownerEmail)
    put("property_code", property.propertyCode)
    put("created_at", property.createdAt)
    put("floor_label", property.floorLabel)
    put("facing", property.facing)
    put("furnishing", property.furnishing)
    put("parking_label", property.parkingLabel)
    put("ownership_type", property.ownershipType)
    put("property_source", property.propertySource)
    put("assigned_agent", property.assignedAgent)
    put("verification_status", property.verificationStatus)
    put("verification_notes", property.verificationNotes)
  }

  private suspend fun syncBuyerToRemote(buyer: BuyerEntity): BuyerEntity {
    val photoUri = syncProfileToRemote(
      profileType = "buyer",
      externalId = buyer.buyerCode,
      photoUri = buyer.profilePhotoUri,
      payload = JSONObject().apply {
        put("buyer_code", buyer.buyerCode)
        put("full_name", buyer.fullName)
        put("phone", buyer.phone)
        put("email", buyer.email)
        put("property_type", buyer.propertyType)
        put("preferred_locations", buyer.preferredLocations)
        put("budget_min", buyer.budgetMin)
        put("budget_max", buyer.budgetMax)
        put("requirement_summary", buyer.requirementSummary)
        put("assigned_agent", buyer.assignedAgent)
        put("status", buyer.status)
        put("notes", buyer.notes)
        put("created_at", buyer.createdAt)
      },
    )
    return buyer.copy(profilePhotoUri = photoUri)
  }

  private suspend fun syncSellerToRemote(seller: SellerEntity): SellerEntity {
    val photoUri = syncProfileToRemote(
      profileType = "seller",
      externalId = seller.sellerCode,
      photoUri = seller.profilePhotoUri,
      payload = JSONObject().apply {
        put("seller_code", seller.sellerCode)
        put("full_name", seller.fullName)
        put("phone", seller.phone)
        put("email", seller.email)
        put("city", seller.city)
        put("category", seller.category)
        put("listed_properties_count", seller.listedPropertiesCount)
        put("inquiries_count", seller.inquiriesCount)
        put("assigned_agent", seller.assignedAgent)
        put("verification_status", seller.verificationStatus)
        put("mandate_notes", seller.mandateNotes)
        put("created_at", seller.createdAt)
      },
    )
    return seller.copy(profilePhotoUri = photoUri)
  }

  private suspend fun syncProfileToRemote(
    profileType: String,
    externalId: String,
    photoUri: String,
    payload: JSONObject,
  ): String {
    val client = apiClient ?: return photoUri
    val token = requireAccessToken()
    val uploadedPhoto = if (photoUri.isBlank() || Uri.parse(photoUri).scheme in setOf("http", "https")) {
      photoUri
    } else {
      client.uploadImage(token, photoUri, "profile_photo", profileType, externalId).getString("url")
    }
    payload.put("photo_uri", uploadedPhoto)
    client.saveProfile(token, profileType, externalId, payload)
    return uploadedPhoto
  }

  suspend fun addPropertyDocument(doc: PropertyDocumentEntity) {
    dao.insertPropertyDocument(doc)
  }

  suspend fun updatePropertyDocument(doc: PropertyDocumentEntity) {
    dao.updatePropertyDocument(doc)
  }

  suspend fun addPropertyActivity(activity: PropertyActivityEntity) {
    dao.insertPropertyActivity(activity)
  }

  suspend fun saveSiteVisit(visit: SiteVisitEntity) {
    dao.insertSiteVisit(syncSiteVisitToRemote(visit))
  }

  suspend fun updateSiteVisit(visit: SiteVisitEntity) {
    dao.updateSiteVisit(syncSiteVisitToRemote(visit))
  }

  private suspend fun syncSiteVisitToRemote(visit: SiteVisitEntity): SiteVisitEntity {
    val client = apiClient ?: return visit
    val externalId = visit.remoteId.ifBlank { "local-${visit.id}" }
    val syncedVisit = visit.copy(remoteId = externalId)
    val lead = dao.getAllLeads().first().firstOrNull { it.id == visit.leadId }
    val property = dao.getAllProperties().first().firstOrNull { it.id == visit.propertyId }
    client.saveProfile(requireAccessToken(), "site_visit", externalId, JSONObject().apply {
      put("visit_code", visit.visitCode)
      put("lead_id", visit.leadId)
      put("lead_remote_id", lead?.remoteId.orEmpty())
      put("lead_name", visit.leadName)
      put("lead_phone", visit.leadPhone)
      put("property_id", visit.propertyId)
      put("property_remote_id", property?.remoteId.orEmpty())
      put("property_title", visit.propertyTitle)
      put("property_summary", visit.propertySummary)
      put("visit_date", visit.visitDate)
      put("visit_time", visit.visitTime)
      put("assigned_agent", visit.assignedAgent)
      put("visit_type", visit.visitType)
      put("meeting_location", visit.meetingLocation)
      put("reminder_preference", visit.reminderPreference)
      put("notes", visit.notes)
      put("status", visit.status)
      put("created_at", visit.createdAt)
      put("buyer_email", visit.buyerEmail)
      put("property_location", visit.propertyLocation)
      put("property_price_short", visit.propertyPriceShort)
      put("cancellation_reason", visit.cancellationReason)
      put("cancellation_details", visit.cancellationDetails)
      put("reschedule_reason", visit.rescheduleReason)
    })
    return syncedVisit
  }

  suspend fun addVisitFeedback(feedback: VisitFeedbackEntity) {
    dao.insertVisitFeedback(feedback)
  }

  suspend fun addVisitFollowUp(followUp: VisitFollowUpEntity) {
    dao.insertVisitFollowUp(followUp)
  }

  suspend fun updateVisitFollowUp(followUp: VisitFollowUpEntity) {
    dao.updateVisitFollowUp(followUp)
  }

  suspend fun saveTransaction(transaction: TransactionEntity): Int {
    return dao.insertTransaction(syncTransactionToRemote(transaction)).toInt()
  }

  suspend fun updateTransaction(transaction: TransactionEntity) {
    dao.updateTransaction(syncTransactionToRemote(transaction))
  }

  private suspend fun syncTransactionToRemote(transaction: TransactionEntity): TransactionEntity {
    val client = apiClient ?: return transaction
    val externalId = transaction.remoteId.ifBlank { "local-${transaction.id}" }
    val syncedTransaction = transaction.copy(remoteId = externalId)
    val property = dao.getAllProperties().first().firstOrNull { it.id == transaction.propertyId }
    client.saveProfile(requireAccessToken(), "transaction", externalId, JSONObject().apply {
      put("txn_code", transaction.txnCode)
      put("date_label", transaction.dateLabel)
      put("property_id", transaction.propertyId)
      put("property_remote_id", property?.remoteId.orEmpty())
      put("property_title", transaction.propertyTitle)
      put("property_location", transaction.propertyLocation)
      put("buyer_name", transaction.buyerName)
      put("buyer_phone", transaction.buyerPhone)
      put("seller_name", transaction.sellerName)
      put("seller_phone", transaction.sellerPhone)
      put("assigned_employee", transaction.assignedEmployee)
      put("channel_partner", transaction.channelPartner)
      put("deal_attribution", transaction.dealAttribution)
      put("amount_full", transaction.amountFull)
      put("amount_short", transaction.amountShort)
      put("deal_stage", transaction.dealStage)
      put("commission_rate", transaction.commissionRate)
      put("total_commission", transaction.totalCommission)
      put("approval_status", transaction.approvalStatus)
      put("payout_status", transaction.payoutStatus)
      put("notes", transaction.notes)
      put("created_at", transaction.createdAt)
    })
    return syncedTransaction
  }

  suspend fun addTransactionTimeline(entry: TransactionTimelineEntity) {
    dao.insertTransactionTimeline(entry)
  }

  suspend fun addCommissionApprovalHistory(entry: CommissionApprovalHistoryEntity) {
    dao.insertCommissionApprovalHistory(entry)
  }

  suspend fun addCommissionPayout(payout: CommissionPayoutEntity) {
    dao.insertCommissionPayout(payout)
  }

  suspend fun updateCommissionPayout(payout: CommissionPayoutEntity) {
    dao.updateCommissionPayout(payout)
  }

  suspend fun updateNotification(notification: NotificationEntity) {
    dao.updateNotification(notification)
  }

  suspend fun markAllNotificationsRead() {
    dao.markAllNotificationsRead()
  }

  suspend fun deleteNotification(id: Int) {
    dao.deleteNotificationById(id)
  }

  suspend fun saveNotificationPreferences(state: NotificationPreferencesState) {
    sessionPrefs.saveNotificationPreferences(state)
  }

  suspend fun saveCompanyProfile(profile: CompanyProfileEntity) {
    val client = apiClient
    if (client == null) {
      dao.upsertCompanyProfile(profile)
      return
    }
    val token = requireAccessToken()
    val logoUri = if (profile.logoUri.isNotBlank() && Uri.parse(profile.logoUri).scheme !in setOf("http", "https")) {
      client.uploadImage(token, profile.logoUri, "company_logo", "company", "me").getString("url")
    } else {
      profile.logoUri
    }
    val updated = profile.copy(logoUri = logoUri)
    val remoteProfile = client.saveCompanyProfile(token, companyProfilePayload(updated))
    dao.upsertCompanyProfile(updated.copy(logoUri = remoteProfile.optString("logo_uri", logoUri)))
  }

  suspend fun deleteCompanyLogo() {
    val client = apiClient
    if (client != null) {
      client.deleteCompanyLogo(requireAccessToken())
    }
    dao.getCompanyProfile().first()?.let { profile ->
      dao.upsertCompanyProfile(profile.copy(logoUri = ""))
    }
  }

  suspend fun authenticateRemote(email: String, password: String): JSONObject =
    (apiClient ?: throw AirPropApiException("The AirProp API is not configured.")).login(email, password)

  suspend fun registerRemote(email: String, password: String, fullName: String, companyProfile: JSONObject): JSONObject =
    (apiClient ?: throw AirPropApiException("The AirProp API is not configured.")).register(email, password, fullName, companyProfile)

  suspend fun saveRemoteAccessToken(token: String) {
    sessionPrefs.saveAccessToken(token)
  }

  suspend fun uploadImage(uri: String, kind: String, profileType: String, externalId: String): String {
    val client = apiClient ?: throw AirPropApiException("The AirProp API is not configured.")
    return client.uploadImage(requireAccessToken(), uri, kind, profileType, externalId).getString("url")
  }

  suspend fun saveRemoteProfile(profileType: String, externalId: String, profileData: JSONObject): JSONObject {
    val client = apiClient ?: throw AirPropApiException("The AirProp API is not configured.")
    return client.saveProfile(requireAccessToken(), profileType, externalId, profileData)
  }

  suspend fun fetchDashboard(): JSONObject {
    val client = apiClient ?: throw AirPropApiException("The AirProp API is not configured.")
    return client.getDashboard(requireAccessToken())
  }

  suspend fun fetchAnalytics(): JSONObject {
    val client = apiClient ?: throw AirPropApiException("The AirProp API is not configured.")
    return client.getAnalytics(requireAccessToken())
  }

  private suspend fun saveRemoteRecord(profileType: String, externalId: String, profileData: JSONObject) {
    val client = apiClient ?: return
    client.saveProfile(requireAccessToken(), profileType, externalId, profileData)
  }

  suspend fun refreshCompanyProfileFromRemote() {
    val client = apiClient ?: return
    val remote = client.getCompanyProfile(requireAccessToken())
    val current = dao.getCompanyProfile().first()
    val profile = current?.copy(
      companyName = remote.optString("company_name", current.companyName),
      businessType = remote.optString("business_type", current.businessType),
      registrationNumber = remote.optString("registration_number", current.registrationNumber),
      website = remote.optString("website", current.website),
      companyDescription = remote.optString("company_description", current.companyDescription),
      companyEmail = remote.optString("company_email", current.companyEmail),
      phoneNumber = remote.optString("phone_number", current.phoneNumber),
      alternatePhoneNumber = remote.optString("alternate_phone_number", current.alternatePhoneNumber),
      officeAddress = remote.optString("office_address", current.officeAddress),
      city = remote.optString("city", current.city),
      state = remote.optString("state", current.state),
      pinCode = remote.optString("pin_code", current.pinCode),
      logoUri = remote.optString("logo_uri", current.logoUri),
      adminName = remote.optString("admin_name", current.adminName),
      adminEmail = remote.optString("admin_email", current.adminEmail),
      adminPhone = remote.optString("admin_phone", current.adminPhone),
      adminRole = remote.optString("admin_role", current.adminRole),
      workspaceName = remote.optString("workspace_name", current.workspaceName),
      workspaceId = remote.optString("workspace_id", current.workspaceId),
      workspaceStatus = remote.optString("workspace_status", current.workspaceStatus),
      accountPlan = remote.optString("account_plan", current.accountPlan),
      registrationType = remote.optString("registration_type", current.registrationType),
      yearEstablished = remote.optString("year_established", current.yearEstablished),
      teamSize = remote.optString("team_size", current.teamSize),
      selectedPlan = remote.optString("selected_plan", current.selectedPlan),
      billingCycle = remote.optString("billing_cycle", current.billingCycle),
    ) ?: companyProfileFromJson(remote)
    dao.upsertCompanyProfile(profile)
  }

  suspend fun refreshRemoteData() {
    val client = apiClient ?: return
    val token = requireAccessToken()
    val remoteLeads = client.listProfiles(token, "lead")
    val remoteProperties = client.listProfiles(token, "property")
    val remoteVisits = client.listProfiles(token, "site_visit")
    val remoteBuyers = client.listProfiles(token, "buyer")
    val remoteSellers = client.listProfiles(token, "seller")
    val remotePartners = client.listProfiles(token, "channel_partner")
    val remoteAgents = client.listProfiles(token, "agent")
    val remoteTransactions = client.listProfiles(token, "transaction")
    val remoteBranches = client.listProfiles(token, "branch")
    val remoteEmployees = client.listEmployees(token)

    val existingLeads = dao.getAllLeads().first()
    val existingProperties = dao.getAllProperties().first()
    val existingVisits = dao.getAllSiteVisits().first()
    val existingBuyers = dao.getAllBuyers().first()
    val existingSellers = dao.getAllSellers().first()
    val existingPartners = dao.getAllChannelPartners().first()
    val existingAgents = dao.getAllIndependentAgents().first()
    val existingTransactions = dao.getAllTransactions().first()
    val existingEmployees = dao.getAllEmployees().first()

    fun profileData(record: JSONObject): JSONObject = record.optJSONObject("profile_data") ?: JSONObject()
    fun externalId(record: JSONObject): String = record.optString("external_id")
    fun JSONArray?.stringItems(): List<String> {
      val array = this ?: return emptyList()
      return List(array.length()) { index -> array.optString(index) }.filter(String::isNotBlank)
    }

    val leadsToStore = remoteLeads.map { record ->
      val data = profileData(record)
      val key = externalId(record)
      val prior = existingLeads.firstOrNull { it.remoteId == key || (it.remoteId.isBlank() && "local-${it.id}" == key) }
      LeadEntity(
        id = prior?.id ?: 0,
        remoteId = key,
        fullName = data.optString("full_name"),
        mobileNumber = data.optString("mobile_number"),
        email = data.optString("email"),
        leadType = data.optString("lead_type"),
        preferredPropertyType = data.optString("preferred_property_type", "Apartment"),
        budgetRange = data.optString("budget_range", ""),
        preferredLocation = data.optString("preferred_location", ""),
        pipelineStage = data.optString("pipeline_stage", "New Lead"),
        leadSource = data.optString("lead_source", ""),
        assignedAgent = data.optString("assigned_agent", ""),
        notes = data.optString("notes", ""),
        createdAt = data.optLong("created_at", System.currentTimeMillis()),
        leadCode = data.optString("lead_code", key),
        requirements = data.optString("requirements", ""),
        leadOwner = data.optString("lead_owner", ""),
        isOverdue = data.optBoolean("is_overdue", false),
      )
    }
    val propertiesToStore = remoteProperties.map { record ->
      val data = profileData(record)
      val key = externalId(record)
      val prior = existingProperties.firstOrNull {
        it.remoteId == key || (it.remoteId.isBlank() && "local-${it.id}" == key)
      }
      PropertyEntity(
        id = prior?.id ?: 0,
        remoteId = key,
        title = data.optString("title"),
        propertyType = data.optString("property_type", "Apartment"),
        listingType = data.optString("listing_type", "Sale"),
        tagsCsv = data.optJSONArray("tags").stringItems().joinToString(","),
        description = data.optString("description", ""),
        address = data.optString("address", ""),
        city = data.optString("city", ""),
        neighborhood = data.optString("neighborhood", ""),
        bedrooms = data.optString("bedrooms", ""),
        bathrooms = data.optString("bathrooms", ""),
        areaSqFt = data.optString("area_sq_ft", ""),
        photoUrisCsv = data.optJSONArray("photo_uris").stringItems().joinToString(","),
        priceDisplay = data.optString("price_display", ""),
        availabilityStatus = data.optString("availability_status", "Available"),
        createdAt = data.optLong("created_at", System.currentTimeMillis()),
        propertyCode = data.optString("property_code", key),
        floorLabel = data.optString("floor_label", ""),
        facing = data.optString("facing", ""),
        furnishing = data.optString("furnishing", ""),
        parkingLabel = data.optString("parking_label", ""),
        ownershipType = data.optString("ownership_type", ""),
        propertySource = data.optString("property_source", ""),
        ownerName = data.optString("owner_name", ""),
        ownerContact = data.optString("owner_contact", ""),
        ownerEmail = data.optString("owner_email", ""),
        assignedAgent = data.optString("assigned_agent", ""),
        verificationStatus = data.optString("verification_status", "Pending"),
        verificationNotes = data.optString("verification_notes", ""),
      )
    }
    val buyersToStore = remoteBuyers.map { record ->
      val data = profileData(record)
      val key = externalId(record)
      val prior = existingBuyers.firstOrNull { it.buyerCode == key }
      BuyerEntity(
        id = prior?.id ?: 0,
        buyerCode = data.optString("buyer_code", key),
        fullName = data.optString("full_name"),
        phone = data.optString("phone"),
        email = data.optString("email"),
        propertyType = data.optString("property_type", ""),
        preferredLocations = data.optString("preferred_locations", ""),
        budgetMin = data.optString("budget_min", ""),
        budgetMax = data.optString("budget_max", ""),
        requirementSummary = data.optString("requirement_summary", ""),
        assignedAgent = data.optString("assigned_agent", ""),
        status = data.optString("status", "Active"),
        notes = data.optString("notes", ""),
        profilePhotoUri = data.optString("photo_uri", ""),
        createdAt = data.optLong("created_at", System.currentTimeMillis()),
      )
    }
    val sellersToStore = remoteSellers.map { record ->
      val data = profileData(record)
      val key = externalId(record)
      val prior = existingSellers.firstOrNull { it.sellerCode == key }
      SellerEntity(
        id = prior?.id ?: 0,
        sellerCode = data.optString("seller_code", key),
        fullName = data.optString("full_name"),
        phone = data.optString("phone"),
        email = data.optString("email"),
        city = data.optString("city", ""),
        category = data.optString("category", "Residential"),
        listedPropertiesCount = data.optInt("listed_properties_count", 0),
        inquiriesCount = data.optInt("inquiries_count", 0),
        assignedAgent = data.optString("assigned_agent", ""),
        verificationStatus = data.optString("verification_status", "Pending"),
        mandateNotes = data.optString("mandate_notes", ""),
        profilePhotoUri = data.optString("photo_uri", ""),
        createdAt = data.optLong("created_at", System.currentTimeMillis()),
      )
    }
    val partnersToStore = remotePartners.map { record ->
      val data = profileData(record)
      val key = externalId(record)
      val prior = existingPartners.firstOrNull { it.partnerCode == key }
      ChannelPartnerEntity(
        id = prior?.id ?: 0,
        partnerCode = data.optString("partner_code", key),
        initials = data.optString("initials", ""),
        avatarColorHex = data.optLong("avatar_color_hex", 0xFF1B64C2L),
        fullName = data.optString("full_name"),
        companyOrTagline = data.optString("company_or_tagline", ""),
        partnerType = data.optString("partner_type", ""),
        role = data.optString("role", ""),
        phone = data.optString("phone", ""),
        email = data.optString("email", ""),
        reraId = data.optString("rera_id", ""),
        city = data.optString("city", ""),
        associatedCompaniesSummary = data.optString("associated_companies_summary", ""),
        joinedDate = data.optString("joined_date", ""),
        verificationStatus = data.optString("verification_status", "Pending"),
        inviteStatus = data.optString("invite_status", "Pending"),
        isActive = data.optBoolean("is_active", true),
        photoUri = data.optString("photo_uri", ""),
      )
    }
    val agentsToStore = remoteAgents.map { record ->
      val data = profileData(record)
      val key = externalId(record)
      val prior = existingAgents.firstOrNull { it.agentCode == key }
      IndependentAgentEntity(
        id = prior?.id ?: 0,
        agentCode = data.optString("agent_code", key),
        initials = data.optString("initials", ""),
        avatarColorHex = data.optLong("avatar_color_hex", 0xFF13345DL),
        fullName = data.optString("full_name"),
        serviceAreas = data.optString("service_areas", ""),
        experienceLabel = data.optString("experience", ""),
        specialization = data.optString("specialization", ""),
        availability = data.optString("availability", ""),
        verificationStatus = data.optString("verification_status", "Pending"),
        companiesCount = data.optInt("companies_count", 0),
        closedDealsCount = data.optInt("closed_deals_count", 0),
        reraId = data.optString("rera_id", ""),
        phone = data.optString("phone", ""),
        photoUri = data.optString("photo_uri", ""),
      )
    }
    val branchesToStore = remoteBranches.map { record ->
      val data = profileData(record)
      BranchEntity(
        branchName = data.optString("branch_name"),
        branchAddress = data.optString("branch_address", ""),
        branchContactNumber = data.optString("branch_contact_number", ""),
      )
    }
    val employeesToStore = remoteEmployees.map { data ->
      val email = data.optString("email")
      val prior = existingEmployees.firstOrNull { it.email.equals(email, ignoreCase = true) }
      EmployeeEntity(
        email = email,
        fullName = data.optString("full_name"),
        phone = data.optString("phone", ""),
        department = data.optString("department", ""),
        role = data.optString("role", "employee"),
        photoUri = data.optString("photo_uri", ""),
        status = data.optString("status", "Active"),
      ).let { employee -> if (prior == null) employee else employee.copy(reportingManager = prior.reportingManager) }
    }

    dao.replaceLeads(leadsToStore)
    dao.replaceProperties(propertiesToStore)
    dao.replaceBuyers(buyersToStore)
    dao.replaceSellers(sellersToStore)
    dao.replaceChannelPartners(partnersToStore)
    dao.replaceIndependentAgents(agentsToStore)
    dao.replaceBranches(branchesToStore)
    dao.replaceEmployees(employeesToStore)

    val refreshedLeads = dao.getAllLeads().first().associateBy { it.remoteId }
    val refreshedProperties = dao.getAllProperties().first().associateBy { it.remoteId }
    val visitsToStore = remoteVisits.map { record ->
      val data = profileData(record)
      val key = externalId(record)
      val prior = existingVisits.firstOrNull { it.remoteId == key || (it.remoteId.isBlank() && "local-${it.id}" == key) }
      val leadId = data.optString("lead_remote_id").takeIf(String::isNotBlank)
        ?.let { refreshedLeads[it]?.id } ?: data.optInt("lead_id")
      val propertyId = data.optString("property_remote_id").takeIf(String::isNotBlank)
        ?.let { refreshedProperties[it]?.id } ?: data.optInt("property_id")
      SiteVisitEntity(
        id = prior?.id ?: 0,
        remoteId = key,
        leadId = leadId,
        leadName = data.optString("lead_name", ""),
        leadPhone = data.optString("lead_phone", ""),
        propertyId = propertyId,
        propertyTitle = data.optString("property_title", ""),
        propertySummary = data.optString("property_summary", ""),
        visitDate = data.optString("visit_date", ""),
        visitTime = data.optString("visit_time", ""),
        assignedAgent = data.optString("assigned_agent", ""),
        visitType = data.optString("visit_type", ""),
        meetingLocation = data.optString("meeting_location", ""),
        reminderPreference = data.optString("reminder_preference", ""),
        notes = data.optString("notes", ""),
        status = data.optString("status", "Scheduled"),
        createdAt = data.optLong("created_at", System.currentTimeMillis()),
        visitCode = data.optString("visit_code", key),
        buyerEmail = data.optString("buyer_email", ""),
        propertyLocation = data.optString("property_location", ""),
        propertyPriceShort = data.optString("property_price_short", ""),
        cancellationReason = data.optString("cancellation_reason", ""),
        cancellationDetails = data.optString("cancellation_details", ""),
        rescheduleReason = data.optString("reschedule_reason", ""),
      )
    }
    val transactionsToStore = remoteTransactions.map { record ->
      val data = profileData(record)
      val key = externalId(record)
      val prior = existingTransactions.firstOrNull { it.remoteId == key || (it.remoteId.isBlank() && "local-${it.id}" == key) }
      val propertyId = data.optString("property_remote_id").takeIf(String::isNotBlank)
        ?.let { refreshedProperties[it]?.id } ?: data.optInt("property_id")
      TransactionEntity(
        id = prior?.id ?: 0,
        remoteId = key,
        txnCode = data.optString("txn_code", key),
        dateLabel = data.optString("date_label", ""),
        propertyId = propertyId,
        propertyTitle = data.optString("property_title", ""),
        propertyLocation = data.optString("property_location", ""),
        buyerName = data.optString("buyer_name", ""),
        buyerPhone = data.optString("buyer_phone", ""),
        sellerName = data.optString("seller_name", ""),
        sellerPhone = data.optString("seller_phone", ""),
        assignedEmployee = data.optString("assigned_employee", ""),
        channelPartner = data.optString("channel_partner", ""),
        dealAttribution = data.optString("deal_attribution", ""),
        amountFull = data.optString("amount_full", ""),
        amountShort = data.optString("amount_short", ""),
        dealStage = data.optString("deal_stage", ""),
        commissionRate = data.optString("commission_rate", ""),
        totalCommission = data.optString("total_commission", ""),
        approvalStatus = data.optString("approval_status", "Pending Approval"),
        payoutStatus = data.optString("payout_status", "Pending Payout"),
        notes = data.optString("notes", ""),
        createdAt = data.optLong("created_at", System.currentTimeMillis()),
      )
    }
    dao.replaceSiteVisits(visitsToStore)
    dao.replaceTransactions(transactionsToStore)
  }

  suspend fun addBranch(branch: BranchEntity) {
    saveRemoteRecord(
      "branch",
      "${branch.branchName.trim().lowercase()}:${branch.branchContactNumber.trim()}",
      JSONObject().apply {
        put("branch_name", branch.branchName)
        put("branch_address", branch.branchAddress)
        put("branch_contact_number", branch.branchContactNumber)
      },
    )
    dao.insertBranch(branch)
  }

  suspend fun saveChannelPartner(partner: ChannelPartnerEntity) {
    dao.insertChannelPartner(syncChannelPartnerToRemote(partner))
  }

  suspend fun updateChannelPartner(partner: ChannelPartnerEntity) {
    dao.updateChannelPartner(syncChannelPartnerToRemote(partner))
  }

  suspend fun registerIndependentAgent(agent: IndependentAgentEntity) {
    dao.insertIndependentAgent(syncAgentToRemote(agent))
  }

  private suspend fun syncChannelPartnerToRemote(partner: ChannelPartnerEntity): ChannelPartnerEntity {
    val photoUri = syncProfileToRemote(
      profileType = "channel_partner",
      externalId = partner.partnerCode,
      photoUri = partner.photoUri,
      payload = JSONObject().apply {
        put("partner_code", partner.partnerCode)
        put("full_name", partner.fullName)
        put("company_or_tagline", partner.companyOrTagline)
        put("partner_type", partner.partnerType)
        put("role", partner.role)
        put("phone", partner.phone)
        put("email", partner.email)
        put("rera_id", partner.reraId)
        put("city", partner.city)
        put("associated_companies_summary", partner.associatedCompaniesSummary)
        put("joined_date", partner.joinedDate)
        put("verification_status", partner.verificationStatus)
        put("invite_status", partner.inviteStatus)
        put("is_active", partner.isActive)
        put("initials", partner.initials)
        put("avatar_color_hex", partner.avatarColorHex)
      },
    )
    return partner.copy(photoUri = photoUri)
  }

  private suspend fun syncAgentToRemote(agent: IndependentAgentEntity): IndependentAgentEntity {
    val photoUri = syncProfileToRemote(
      profileType = "agent",
      externalId = agent.agentCode,
      photoUri = agent.photoUri,
      payload = JSONObject().apply {
        put("agent_code", agent.agentCode)
        put("full_name", agent.fullName)
        put("service_areas", agent.serviceAreas)
        put("experience", agent.experienceLabel)
        put("specialization", agent.specialization)
        put("availability", agent.availability)
        put("verification_status", agent.verificationStatus)
        put("companies_count", agent.companiesCount)
        put("closed_deals_count", agent.closedDealsCount)
        put("rera_id", agent.reraId)
        put("phone", agent.phone)
        put("initials", agent.initials)
        put("avatar_color_hex", agent.avatarColorHex)
      },
    )
    return agent.copy(photoUri = photoUri)
  }

  suspend fun sendInvitation(invitation: InvitationEntity) {
    saveRemoteRecord(
      "invitation",
      invitation.email.trim().lowercase(),
      JSONObject().apply {
        put("email", invitation.email)
        put("recipient_name", invitation.recipientName)
        put("company_or_role", invitation.companyOrRole)
        put("phone", invitation.phone)
        put("partnership_role", invitation.partnershipRole)
        put("commission_percent", invitation.commissionPercent)
        put("invite_expiry", invitation.inviteExpiry)
        put("assigned_project_scope", invitation.assignedProjectScope)
        put("invitation_note", invitation.invitationNote)
        put("status", invitation.status)
        put("sent_date", invitation.sentDate)
      },
    )
    dao.insertInvitation(invitation)
  }

  suspend fun updateInvitation(invitation: InvitationEntity) {
    saveRemoteRecord(
      "invitation",
      invitation.email.trim().lowercase(),
      JSONObject().apply {
        put("email", invitation.email)
        put("recipient_name", invitation.recipientName)
        put("company_or_role", invitation.companyOrRole)
        put("phone", invitation.phone)
        put("partnership_role", invitation.partnershipRole)
        put("commission_percent", invitation.commissionPercent)
        put("invite_expiry", invitation.inviteExpiry)
        put("assigned_project_scope", invitation.assignedProjectScope)
        put("invitation_note", invitation.invitationNote)
        put("status", invitation.status)
        put("sent_date", invitation.sentDate)
      },
    )
    dao.updateInvitation(invitation)
  }

  suspend fun addTeamInvite(invite: TeamMemberInviteEntity) {
    dao.insertTeamInvite(invite)
  }

  suspend fun createTeamInvitation(invite: TeamMemberInviteEntity): JSONObject? {
    val client = apiClient ?: run {
      dao.insertTeamInvite(invite)
      return null
    }
    val result = client.createTeamInvitation(requireAccessToken(), JSONObject().apply {
      put("email", invite.employeeEmail)
      put("full_name", invite.employeeName)
      put("department", invite.department)
      put("role", invite.role.lowercase().let { if (it == "manager" || it == "agent") it else "employee" })
      put("manager_name", invite.reportingManager)
    })
    dao.insertTeamInvite(invite)
    return result
  }

  suspend fun updateEmployeeProfile(employeeId: Int, employee: EmployeeEntity) {
    val client = apiClient ?: run {
      dao.upsertEmployee(employee)
      return
    }
    val token = requireAccessToken()
    val photoUri = if (employee.photoUri.isBlank() || Uri.parse(employee.photoUri).scheme in setOf("http", "https")) {
      employee.photoUri
    } else {
      client.uploadImage(token, employee.photoUri, "profile_photo", "employee", employee.email)
        .getString("url")
    }
    client.updateEmployee(
      token,
      employeeId,
      JSONObject().apply {
        put("full_name", employee.fullName)
        put("phone", employee.phone)
        put("department", employee.department)
        put("role", employee.role.lowercase().let { if (it == "manager" || it == "agent") it else "employee" })
        put("manager_id", org.json.JSONObject.NULL)
        put("photo_uri", photoUri)
        put("status", employee.status)
      },
    )
    dao.upsertEmployee(employee.copy(photoUri = photoUri))
  }

  suspend fun deactivateEmployee(employeeId: Int, email: String) {
    val client = apiClient
    if (client != null) client.deactivateEmployee(requireAccessToken(), employeeId)
    dao.deleteEmployee(email)
  }

  suspend fun addVerificationDoc(doc: VerificationDocumentEntity) {
    dao.insertVerificationDocument(doc)
  }

  suspend fun setAuthenticated(authenticated: Boolean, rememberMe: Boolean, email: String) {
    sessionPrefs.setAuthenticated(authenticated, rememberMe, email)
  }

  suspend fun registerWorkspaceAdmin(email: String, password: String) {
    sessionPrefs.registerAdminCredentials(email, password)
  }

  suspend fun setRemoteSession(email: String, token: String, rememberMe: Boolean) {
    sessionPrefs.setAuthenticated(authenticated = true, rememberMe = rememberMe, email = email, accessToken = token)
  }

  suspend fun resetPassword(email: String, newPassword: String) {
    sessionPrefs.updatePassword(email, newPassword)
  }

  suspend fun signOut() {
    sessionPrefs.signOut()
  }

  private suspend fun requireAccessToken(): String {
    val token = sessionPrefs.sessionFlow.first().accessToken
    if (token.isBlank()) throw AirPropApiException("Please sign in again to continue.")
    return token
  }

  fun companyProfilePayload(profile: CompanyProfileEntity): JSONObject = JSONObject().apply {
    put("company_name", profile.companyName)
    put("business_type", profile.businessType)
    put("registration_number", profile.registrationNumber)
    put("website", profile.website)
    put("company_description", profile.companyDescription)
    put("company_email", profile.companyEmail)
    put("phone_number", profile.phoneNumber)
    put("alternate_phone_number", profile.alternatePhoneNumber)
    put("office_address", profile.officeAddress)
    put("city", profile.city)
    put("state", profile.state)
    put("pin_code", profile.pinCode)
    put("logo_uri", profile.logoUri)
    put("is_verified", profile.isVerified)
    put("admin_name", profile.adminName)
    put("admin_email", profile.adminEmail)
    put("admin_phone", profile.adminPhone)
    put("admin_role", profile.adminRole)
    put("workspace_name", profile.workspaceName)
    put("workspace_id", profile.workspaceId)
    put("workspace_status", profile.workspaceStatus)
    put("account_plan", profile.accountPlan)
    put("registration_type", profile.registrationType)
    put("year_established", profile.yearEstablished)
    put("team_size", profile.teamSize)
    put("selected_plan", profile.selectedPlan)
    put("billing_cycle", profile.billingCycle)
  }

  private fun companyProfileFromJson(remote: JSONObject): CompanyProfileEntity = CompanyProfileEntity(
    id = 1,
    companyName = remote.optString("company_name"),
    businessType = remote.optString("business_type"),
    registrationNumber = remote.optString("registration_number"),
    website = remote.optString("website"),
    companyDescription = remote.optString("company_description"),
    companyEmail = remote.optString("company_email"),
    phoneNumber = remote.optString("phone_number"),
    alternatePhoneNumber = remote.optString("alternate_phone_number"),
    officeAddress = remote.optString("office_address"),
    city = remote.optString("city"),
    state = remote.optString("state"),
    pinCode = remote.optString("pin_code"),
    logoUri = remote.optString("logo_uri"),
    isVerified = remote.optBoolean("is_verified"),
    adminName = remote.optString("admin_name"),
    adminEmail = remote.optString("admin_email"),
    adminPhone = remote.optString("admin_phone"),
    adminRole = remote.optString("admin_role"),
    workspaceName = remote.optString("workspace_name"),
    workspaceId = remote.optString("workspace_id"),
    workspaceStatus = remote.optString("workspace_status"),
    accountPlan = remote.optString("account_plan"),
    registrationType = remote.optString("registration_type"),
    yearEstablished = remote.optString("year_established"),
    teamSize = remote.optString("team_size"),
    selectedPlan = remote.optString("selected_plan"),
    billingCycle = remote.optString("billing_cycle"),
  )
}
