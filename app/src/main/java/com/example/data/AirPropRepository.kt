package com.example.data

import kotlinx.coroutines.flow.Flow

class AirPropRepository(
  private val dao: AirPropDao,
  private val sessionPrefs: SessionPreferences,
) {
  val leads: Flow<List<LeadEntity>> = dao.getAllLeads()
  val properties: Flow<List<PropertyEntity>> = dao.getAllProperties()
  val siteVisits: Flow<List<SiteVisitEntity>> = dao.getAllSiteVisits()
  val companyProfile: Flow<CompanyProfileEntity?> = dao.getCompanyProfile()
  val branches: Flow<List<BranchEntity>> = dao.getAllBranches()
  val channelPartners: Flow<List<ChannelPartnerEntity>> = dao.getAllChannelPartners()
  val independentAgents: Flow<List<IndependentAgentEntity>> = dao.getAllIndependentAgents()
  val invitations: Flow<List<InvitationEntity>> = dao.getAllInvitations()
  val teamInvites: Flow<List<TeamMemberInviteEntity>> = dao.getAllTeamInvites()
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
          yearEstablished = "2018",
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
          lastActivityLabel = "Last: Dec 9",
          nextFollowUpLabel = "Next: Dec 12",
          assignedDateLabel = "Dec 5, 2026",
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
          lastActivityLabel = "Last: Dec 10",
          nextFollowUpLabel = "Next: Dec 13",
          assignedDateLabel = "Dec 6, 2026",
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
          lastActivityLabel = "Last: Dec 9",
          nextFollowUpLabel = "Next: Dec 11",
          assignedDateLabel = "Dec 4, 2026",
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
          lastActivityLabel = "Last: Dec 7",
          nextFollowUpLabel = "Overdue: Dec 9",
          isOverdue = true,
          assignedDateLabel = "Dec 7, 2026",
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
          lastActivityLabel = "Last: Dec 8",
          nextFollowUpLabel = "Next: Dec 15",
          assignedDateLabel = "Dec 3, 2026",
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
          lastActivityLabel = "Last: Dec 5",
          nextFollowUpLabel = "Completed",
          assignedDateLabel = "Nov 28, 2026",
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
          lastActivityLabel = "Last: Dec 6",
          nextFollowUpLabel = "Next: Dec 16",
          assignedDateLabel = "Dec 1, 2026",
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
          visitDate = "Today, 10 Dec",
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
          visitDate = "12 Dec 2026",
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
          visitDate = "08 Dec 2026",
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
          visitDate = "06 Dec 2026",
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
          joinedDate = "Nov 18, 2026",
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
          joinedDate = "Dec 1, 2026",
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
          joinedDate = "Dec 8, 2026",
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
          joinedDate = "Dec 6, 2026",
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
          sentDate = "Dec 8, 2026",
          statusDateLabel = "Expires: Dec 15, 2026",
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
          sentDate = "Nov 16, 2026",
          statusDateLabel = "Accepted: Nov 18, 2026",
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
          sentDate = "Nov 28, 2026",
          statusDateLabel = "Declined: Nov 30, 2026",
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
          sentDate = "Nov 10, 2026",
          statusDateLabel = "Expired: Nov 17, 2026",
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
          sentDate = "Nov 22, 2026",
          statusDateLabel = "Cancelled: Nov 24, 2026",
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
          description = "Tour booked for The Meridian Loft 12A on Dec 14 at 11:00 AM with Rahul Kumar.",
          actor = "Rahul Kumar",
          timeLabel = "Dec 10 • 10:15 AM",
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
          timeLabel = "Dec 9 • 3:40 PM",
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
          timeLabel = "Dec 7 • 11:00 AM",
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
          timeLabel = "Dec 7 • 12:15 PM",
          createdAt = now - 30000L,
        ),
      )
      dao.insertLeadActivity(
        LeadActivityEntity(
          leadId = firstLeadId,
          category = "Follow-ups",
          title = "Follow-up Scheduled",
          description = "Follow-up call scheduled for Dec 12 at 11:30 AM (15m reminder set).",
          actor = "Rahul Kumar",
          timeLabel = "Dec 6 • 5:00 PM",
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
          timeLabel = "Dec 6 • 4:45 PM",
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
          timeLabel = "Dec 5 • 2:10 PM",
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
          timeLabel = "Dec 2 • 9:30 AM",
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
          dateLabel = "Dec 9, 2026",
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
          dateLabel = "Dec 12, 2026",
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
          dateLabel = "Dec 13, 2026",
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
          dateLabel = "Dec 9, 2026",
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
          dateLabel = "Dec 5, 2026",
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
          dateLabel = "Dec 2, 2026",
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
          notes = "Mandate paused until Q1 2027 budget approval.",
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
          dateLabel = "Dec 9, 4:15 PM",
          summary = "Confirmed ₹3.15 Cr offer interest for The Meridian Loft 12A.",
          loggedBy = "Rahul Kumar",
          nextFollowUpHint = "Next follow-up: Dec 12",
          createdAt = now,
        ),
      )
      dao.insertCommunicationRecord(
        CommunicationRecordEntity(
          entityType = "Buyer",
          entityId = firstBuyerId,
          commType = "Meeting",
          dateLabel = "Dec 8, 11:00 AM",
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
          dateLabel = "Dec 6, 2:30 PM",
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
          dateLabel = "Dec 9, 5:45 PM",
          summary = "Offer Review Call: Discussed ₹3.15 Cr offer from Ananya Sharma.",
          loggedBy = "Rahul Kumar",
          nextFollowUpHint = "Counter-offer review: Dec 11",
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
          joinedDate = "Nov 18, 2026",
          leadsReferredCount = 14,
          status = "Active",
          historyMeta = "Invited by Arjun Mehta",
          historyDateLabel = "Nov 18",
        ),
      )
      dao.insertCompanyRelationship(
        CompanyRelationshipEntity(
          partnerCode = "#IA-1088",
          companyName = "Crestline Advisors",
          roleTierLabel = "Authorized Partner • 1.5% Tier",
          permissionsSummary = "Submit Leads Only (Isolated)",
          joinedDate = "Oct 4, 2026",
          leadsReferredCount = 8,
          status = "Active",
          historyMeta = "Accepted partner terms",
          historyDateLabel = "Oct 4",
        ),
      )
      dao.insertCompanyRelationship(
        CompanyRelationshipEntity(
          partnerCode = "#IA-1088",
          companyName = "Metro Realty",
          roleTierLabel = "Lead Referral Partner",
          permissionsSummary = "Submit Leads Only",
          joinedDate = "Oct 19, 2026",
          leadsReferredCount = 0,
          status = "Rejected",
          historyMeta = "Commission terms declined",
          historyDateLabel = "Oct 19",
        ),
      )
      dao.insertCompanyRelationship(
        CompanyRelationshipEntity(
          partnerCode = "#IA-1088",
          companyName = "Apex Urban",
          roleTierLabel = "Authorized Partner",
          permissionsSummary = "Submit Leads Only",
          joinedDate = "Sep 2, 2026",
          leadsReferredCount = 5,
          status = "Terminated",
          historyMeta = "Ended by mutual agreement",
          historyDateLabel = "Sep 2",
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
          subtitle = "Compliance Team • 09 Dec 2026, 11:20 AM",
          dotColorType = "green",
          createdAt = now,
        ),
      )
      dao.insertPropertyActivity(
        PropertyActivityEntity(
          propertyId = firstPropertyId,
          title = "Asking Price Updated to ₹3.45 Cr",
          subtitle = "Priya Nair (from ₹3.55 Cr) • 07 Dec 2026, 04:15 PM",
          dotColorType = "blue",
          createdAt = now - 10000L,
        ),
      )
      dao.insertPropertyActivity(
        PropertyActivityEntity(
          propertyId = firstPropertyId,
          title = "Property Listed in Inventory",
          subtitle = "Priya Nair • 02 Dec 2026, 10:05 AM",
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
          dateLabel = "11 Dec 2026",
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
          dateLabel = "09 Dec 2026",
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
          dateLabel = "09 Dec 2026",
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
          dateLabel = "06 Dec 2026",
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
          dateLabel = "04 Dec 2026",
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
          dateLabel = "01 Dec 2026",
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
          subtitle = "09 Dec 2026 • Sale deed draft under review",
          dotColorType = "amber",
          createdAt = now,
        ),
      )
      dao.insertTransactionTimeline(
        TransactionTimelineEntity(
          transactionId = firstTxnId,
          title = "Agreement & Token Received",
          subtitle = "05 Dec 2026 • Priya Nair",
          dotColorType = "green",
          createdAt = now - 10000L,
        ),
      )
      dao.insertTransactionTimeline(
        TransactionTimelineEntity(
          transactionId = firstTxnId,
          title = "Negotiation & Initial Discussion",
          subtitle = "01 Dec 2026 • Ananya Sharma",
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
          subtitle = "Priya Nair • 09 Dec 2026, 06:10 PM",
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
          payoutDate = "08 Dec 2026",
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
          timeLabel = "10 Dec 2026 • 04:15 PM",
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
          timeLabel = "10 Dec 2026 • 02:30 PM",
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
          title = "Upcoming Site Visit Today at 04:30 PM",
          summary = "The Meridian Loft • Buyer: Ananya Sharma",
          detailBody = "Reminder for scheduled in-person tour VISIT-MUM-409 at Tower B Main Lobby for The Meridian Loft — Unit 14B.",
          timeLabel = "10 Dec 2026 • 11:00 AM",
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
          timeLabel = "09 Dec 2026 • 05:45 PM",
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
          timeLabel = "09 Dec 2026 • 03:20 PM",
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
          timeLabel = "08 Dec 2026 • 10:15 AM",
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
    dao.insertLead(lead)
  }

  suspend fun updateLead(lead: LeadEntity) {
    dao.updateLead(lead)
  }

  suspend fun addLeadActivity(activity: LeadActivityEntity) {
    dao.insertLeadActivity(activity)
  }

  suspend fun addFollowUp(followUp: FollowUpEntity) {
    dao.insertFollowUp(followUp)
  }

  suspend fun updateFollowUp(followUp: FollowUpEntity) {
    dao.updateFollowUp(followUp)
  }

  suspend fun addLeadAssignmentHistory(entry: LeadAssignmentHistoryEntity) {
    dao.insertLeadAssignmentHistory(entry)
  }

  suspend fun saveBuyer(buyer: BuyerEntity): Int {
    return dao.insertBuyer(buyer).toInt()
  }

  suspend fun updateBuyer(buyer: BuyerEntity) {
    dao.updateBuyer(buyer)
  }

  suspend fun saveSeller(seller: SellerEntity): Int {
    return dao.insertSeller(seller).toInt()
  }

  suspend fun updateSeller(seller: SellerEntity) {
    dao.updateSeller(seller)
  }

  suspend fun addCommunicationRecord(record: CommunicationRecordEntity) {
    dao.insertCommunicationRecord(record)
  }

  suspend fun updateCompanyRelationship(relationship: CompanyRelationshipEntity) {
    dao.updateCompanyRelationship(relationship)
  }

  suspend fun saveProperty(property: PropertyEntity) {
    dao.insertProperty(property)
  }

  suspend fun updateProperty(property: PropertyEntity) {
    dao.updateProperty(property)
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
    dao.insertSiteVisit(visit)
  }

  suspend fun updateSiteVisit(visit: SiteVisitEntity) {
    dao.updateSiteVisit(visit)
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
    return dao.insertTransaction(transaction).toInt()
  }

  suspend fun updateTransaction(transaction: TransactionEntity) {
    dao.updateTransaction(transaction)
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
    dao.upsertCompanyProfile(profile)
  }

  suspend fun addBranch(branch: BranchEntity) {
    dao.insertBranch(branch)
  }

  suspend fun saveChannelPartner(partner: ChannelPartnerEntity) {
    dao.insertChannelPartner(partner)
  }

  suspend fun updateChannelPartner(partner: ChannelPartnerEntity) {
    dao.updateChannelPartner(partner)
  }

  suspend fun registerIndependentAgent(agent: IndependentAgentEntity) {
    dao.insertIndependentAgent(agent)
  }

  suspend fun sendInvitation(invitation: InvitationEntity) {
    dao.insertInvitation(invitation)
  }

  suspend fun updateInvitation(invitation: InvitationEntity) {
    dao.updateInvitation(invitation)
  }

  suspend fun addTeamInvite(invite: TeamMemberInviteEntity) {
    dao.insertTeamInvite(invite)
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

  suspend fun resetPassword(email: String, newPassword: String) {
    sessionPrefs.updatePassword(email, newPassword)
  }

  suspend fun signOut() {
    sessionPrefs.signOut()
  }
}
