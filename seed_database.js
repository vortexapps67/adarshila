const https = require('https');

const DB_URL = process.env.FIREBASE_DATABASE_URL || "https://shop-1e207-default-rtdb.firebaseio.com";

const seedData = {
  system_info: {
    institute_name: "AADHARSHILA",
    tagline: "IIT-JEE / NEET / FOUNDATION",
    version: "1.0",
    last_updated: new Date().toISOString(),
    status: "active"
  },
  classes: {
    "c_5": { id: "5th", name: "Class 5th", category: "Junior Foundation" },
    "c_6": { id: "6th", name: "Class 6th", category: "Junior Foundation" },
    "c_7": { id: "7th", name: "Class 7th", category: "Junior Foundation" },
    "c_8": { id: "8th", name: "Class 8th", category: "Pre-Foundation" },
    "c_9": { id: "9th", name: "Class 9th", category: "Foundation" },
    "c_10": { id: "10th", name: "Class 10th", category: "Foundation" },
    "c_11": { id: "11th", name: "Class 11th", category: "Target JEE/NEET" },
    "c_12": { id: "12th", name: "Class 12th", category: "Target JEE/NEET" }
  },
  batches: {
    "b_12_jee": { id: "b_12_jee", name: "Batch JEE-Target", classId: "12th", targetExam: "IIT-JEE" },
    "b_12_neet": { id: "b_12_neet", name: "Batch NEET-Target", classId: "12th", targetExam: "NEET" },
    "b_11_jee": { id: "b_11_jee", name: "Batch JEE-A1", classId: "11th", targetExam: "IIT-JEE" },
    "b_11_neet": { id: "b_11_neet", name: "Batch NEET-M1", classId: "11th", targetExam: "NEET" },
    "b_10_fnd": { id: "b_10_fnd", name: "Foundation-Elite", classId: "10th", targetExam: "Olympiad / Foundation" }
  },
  users: {
    "ADM001": {
      id: "ADM001",
      name: "Dr. R. K. Sharma",
      role: "ADMIN",
      title: "Director & Head Administrator",
      email: "director@aadharshila.edu",
      phone: "+91 98100 12345",
      password: "password123",
      isActive: true,
      lastLogin: new Date().toISOString()
    },
    "REC001": {
      id: "REC001",
      name: "Pooja Verma",
      role: "RECEPTION",
      title: "Front Desk & Operations Coordinator",
      email: "reception@aadharshila.edu",
      phone: "+91 98100 67890",
      password: "password123",
      isActive: true,
      lastLogin: new Date().toISOString()
    },
    "TCH101": {
      id: "TCH101",
      name: "Prof. Alok Gupta",
      role: "TEACHER",
      title: "Senior Faculty - Physics (Ex-IIT Roorkee)",
      email: "alok.physics@aadharshila.edu",
      phone: "+91 98100 11223",
      password: "password123",
      subjects: ["Physics"],
      assignedClasses: ["11th", "12th"],
      isActive: true
    },
    "TCH102": {
      id: "TCH102",
      name: "Dr. Sunita Mehta",
      role: "TEACHER",
      title: "Senior Faculty - Chemistry (PhD)",
      email: "sunita.chem@aadharshila.edu",
      phone: "+91 98100 22334",
      password: "password123",
      subjects: ["Chemistry"],
      assignedClasses: ["11th", "12th"],
      isActive: true
    },
    "TCH103": {
      id: "TCH103",
      name: "Er. Vivek Rastogi",
      role: "TEACHER",
      title: "Senior Faculty - Mathematics (IIT Delhi)",
      email: "vivek.maths@aadharshila.edu",
      phone: "+91 98100 33445",
      password: "password123",
      subjects: ["Mathematics"],
      assignedClasses: ["11th", "12th"],
      isActive: true
    },
    "TCH104": {
      id: "TCH104",
      name: "Dr. Ananya Ray",
      role: "TEACHER",
      title: "Senior Faculty - Biology (AIIMS)",
      email: "ananya.bio@aadharshila.edu",
      phone: "+91 98100 44556",
      password: "password123",
      subjects: ["Biology"],
      assignedClasses: ["11th", "12th"],
      isActive: true
    },
    "STU202601": {
      id: "STU202601",
      name: "Aarav Sharma",
      role: "STUDENT",
      classId: "12th",
      batchId: "b_12_jee",
      batchName: "Batch JEE-Target",
      rollNo: "JEE-12-042",
      email: "aarav.sharma@student.aadharshila.edu",
      phone: "+91 98765 43210",
      guardianName: "Sanjay Sharma",
      guardianPhone: "+91 98765 00001",
      password: "password123",
      isActive: true
    },
    "STU202602": {
      id: "STU202602",
      name: "Ishita Gupta",
      role: "STUDENT",
      classId: "12th",
      batchId: "b_12_neet",
      batchName: "Batch NEET-Target",
      rollNo: "NEET-12-019",
      email: "ishita.gupta@student.aadharshila.edu",
      phone: "+91 98112 23344",
      guardianName: "Rajeev Gupta",
      guardianPhone: "+91 98112 00002",
      password: "password123",
      isActive: true
    },
    "STU202603": {
      id: "STU202603",
      name: "Rohan Verma",
      role: "STUDENT",
      classId: "11th",
      batchId: "b_11_jee",
      batchName: "Batch JEE-A1",
      rollNo: "JEE-11-015",
      email: "rohan.verma@student.aadharshila.edu",
      phone: "+91 98223 34455",
      guardianName: "Manoj Verma",
      guardianPhone: "+91 98223 00003",
      password: "password123",
      isActive: true
    },
    "STU202604": {
      id: "STU202604",
      name: "Sneha Patel",
      role: "STUDENT",
      classId: "11th",
      batchId: "b_11_neet",
      batchName: "Batch NEET-M1",
      rollNo: "NEET-11-028",
      email: "sneha.patel@student.aadharshila.edu",
      phone: "+91 98334 45566",
      guardianName: "Kirit Patel",
      guardianPhone: "+91 98334 00004",
      password: "password123",
      isActive: true
    },
    "STU202605": {
      id: "STU202605",
      name: "Aditya Singh",
      role: "STUDENT",
      classId: "10th",
      batchId: "b_10_fnd",
      batchName: "Foundation-Elite",
      rollNo: "FND-10-007",
      email: "aditya.singh@student.aadharshila.edu",
      phone: "+91 98445 56677",
      guardianName: "Dharmendra Singh",
      guardianPhone: "+91 98445 00005",
      password: "password123",
      isActive: true
    }
  },
  attendance_summary: {
    "STU202601": {
      studentId: "STU202601",
      totalDays: 65,
      presentDays: 60,
      absentDays: 4,
      lateDays: 1,
      attendancePercentage: 92.3
    },
    "STU202602": {
      studentId: "STU202602",
      totalDays: 65,
      presentDays: 63,
      absentDays: 2,
      lateDays: 0,
      attendancePercentage: 96.9
    }
  },
  attendance_records: {
    "rec_20261128_12th_b_12_jee": {
      id: "rec_20261128_12th_b_12_jee",
      date: "2026-11-28",
      classId: "12th",
      batchId: "b_12_jee",
      status: "SUBMITTED",
      markedBy: "TCH101",
      markedByName: "Prof. Alok Gupta",
      submittedAt: "2026-11-28T09:15:00Z",
      records: {
        "STU202601": { studentId: "STU202601", studentName: "Aarav Sharma", status: "PRESENT" }
      }
    },
    "rec_20261127_12th_b_12_jee": {
      id: "rec_20261127_12th_b_12_jee",
      date: "2026-11-27",
      classId: "12th",
      batchId: "b_12_jee",
      status: "SUBMITTED",
      markedBy: "TCH103",
      markedByName: "Er. Vivek Rastogi",
      submittedAt: "2026-11-27T09:10:00Z",
      records: {
        "STU202601": { studentId: "STU202601", studentName: "Aarav Sharma", status: "PRESENT" }
      }
    },
    "rec_20261126_12th_b_12_jee": {
      id: "rec_20261126_12th_b_12_jee",
      date: "2026-11-26",
      classId: "12th",
      batchId: "b_12_jee",
      status: "SUBMITTED",
      markedBy: "TCH102",
      markedByName: "Dr. Sunita Mehta",
      submittedAt: "2026-11-26T09:20:00Z",
      records: {
        "STU202601": { studentId: "STU202601", studentName: "Aarav Sharma", status: "ABSENT" }
      }
    }
  },
  tests: {
    "t_001": {
      id: "t_001",
      name: "All India Test Series (AITS-04) - JEE Advanced Pattern",
      date: "2026-11-20",
      classId: "12th",
      batchId: "b_12_jee",
      maxMarks: 300,
      status: "PUBLISHED",
      createdBy: "TCH101",
      createdByName: "Prof. Alok Gupta",
      subjects: ["Physics", "Chemistry", "Mathematics"]
    },
    "t_002": {
      id: "t_002",
      name: "Minor Test 07: Modern Physics & Wave Optics",
      date: "2026-11-12",
      classId: "12th",
      batchId: "b_12_jee",
      maxMarks: 100,
      status: "PUBLISHED",
      createdBy: "TCH101",
      createdByName: "Prof. Alok Gupta",
      subjects: ["Physics"]
    },
    "t_003": {
      id: "t_003",
      name: "JEE Advanced Full Syllabus Mock - 05",
      date: "2026-12-06",
      classId: "12th",
      batchId: "b_12_jee",
      maxMarks: 300,
      status: "UPCOMING",
      createdBy: "TCH103",
      createdByName: "Er. Vivek Rastogi",
      subjects: ["Physics", "Chemistry", "Mathematics"]
    }
  },
  test_results: {
    "res_t001_stu01": {
      id: "res_t001_stu01",
      testId: "t_001",
      testName: "All India Test Series (AITS-04) - JEE Advanced Pattern",
      studentId: "STU202601",
      studentName: "Aarav Sharma",
      classId: "12th",
      totalMarks: 264,
      maxMarks: 300,
      percentage: 88.0,
      subjectMarks: [
        { subject: "Physics", marks: 88, maxMarks: 100 },
        { subject: "Chemistry", marks: 82, maxMarks: 100 },
        { subject: "Mathematics", marks: 94, maxMarks: 100 }
      ],
      publishedAt: "2026-11-22T14:30:00Z"
    },
    "res_t002_stu01": {
      id: "res_t002_stu01",
      testId: "t_002",
      testName: "Minor Test 07: Modern Physics & Wave Optics",
      studentId: "STU202601",
      studentName: "Aarav Sharma",
      classId: "12th",
      totalMarks: 91,
      maxMarks: 100,
      percentage: 91.0,
      subjectMarks: [
        { subject: "Physics", marks: 91, maxMarks: 100 }
      ],
      publishedAt: "2026-11-14T11:00:00Z"
    }
  },
  announcements: {
    "ann_001": {
      id: "ann_001",
      title: "Schedule for Special Doubt Clearing Sessions (JEE 2027)",
      content: "Dedicated 1-on-1 doubt sessions are arranged from 3:30 PM to 5:30 PM every Tuesday and Thursday in Room 102. Students are advised to register their topics with reception.",
      authorId: "ADM001",
      authorName: "Dr. R. K. Sharma (Director)",
      authorRole: "ADMIN",
      targetAudience: "Classes 11th & 12th",
      targetClass: "12th",
      isPinned: true,
      publishedAt: "2026-11-27T08:00:00Z",
      attachments: [
        { name: "Doubt_Session_Roster_Nov2026.pdf", type: "PDF", url: "https://shop-1e207-default-rtdb.firebaseio.com/files/roster.pdf" }
      ]
    },
    "ann_002": {
      id: "ann_002",
      title: "National Science Olympiad (NSO) Registration Open",
      content: "Registrations for the upcoming National Science Olympiad are now open at the Reception desk. Last date to submit forms is December 5th.",
      authorId: "REC001",
      authorName: "Pooja Verma (Reception)",
      authorRole: "RECEPTION",
      targetAudience: "Everyone",
      targetClass: "ALL",
      isPinned: false,
      publishedAt: "2026-11-26T10:30:00Z",
      attachments: []
    },
    "ann_003": {
      id: "ann_003",
      title: "Revision Formula Handout - Electrostatics & Magnetism",
      content: "Please find the compiled formula booklet for Physics Chapters 1-4. Review all derivations before the next mock test.",
      authorId: "TCH101",
      authorName: "Prof. Alok Gupta",
      authorRole: "TEACHER",
      targetAudience: "Class 12th JEE",
      targetClass: "12th",
      isPinned: false,
      publishedAt: "2026-11-25T16:00:00Z",
      attachments: [
        { name: "Physics_Formula_Booklet.pdf", type: "PDF", url: "https://shop-1e207-default-rtdb.firebaseio.com/files/physics_formulas.pdf" }
      ]
    }
  },
  homework: {
    "hw_001": {
      id: "hw_001",
      title: "Rotational Dynamics & Moment of Inertia - DPP 04",
      description: "Solve problems 1 to 35 from DPP sheet. Special attention to questions involving rolling without slipping on inclined planes.",
      classId: "12th",
      batchId: "b_12_jee",
      subject: "Physics",
      deadline: "2026-12-01T23:59:00Z",
      authorId: "TCH101",
      authorName: "Prof. Alok Gupta",
      createdAt: "2026-11-28T11:00:00Z",
      attachments: [
        { name: "DPP_04_Rotational_Dynamics.pdf", type: "PDF", url: "https://shop-1e207-default-rtdb.firebaseio.com/files/dpp04.pdf" }
      ]
    },
    "hw_002": {
      id: "hw_002",
      title: "Coordination Chemistry - Isomerism Exercise",
      description: "Complete NCERT exercises and Level-2 questions on Geometrical and Optical Isomerism in coordination complexes.",
      classId: "12th",
      batchId: "b_12_jee",
      subject: "Chemistry",
      deadline: "2026-12-02T23:59:00Z",
      authorId: "TCH102",
      authorName: "Dr. Sunita Mehta",
      createdAt: "2026-11-27T15:00:00Z",
      attachments: []
    },
    "hw_003": {
      id: "hw_003",
      title: "Definite Integration & Properties - Level 2",
      description: "Solve problems 15-40 from the Advanced Workbook. Apply King's Property and Leibnitz Rule.",
      classId: "12th",
      batchId: "b_12_jee",
      subject: "Mathematics",
      deadline: "2026-11-30T18:00:00Z",
      authorId: "TCH103",
      authorName: "Er. Vivek Rastogi",
      createdAt: "2026-11-27T14:00:00Z",
      attachments: []
    }
  },
  timetables: {
    "tt_12_regular": {
      id: "tt_12_regular",
      classId: "12th",
      batchId: "b_12_jee",
      type: "REGULAR",
      effectiveFrom: "2026-11-01",
      effectiveTo: "2026-12-31",
      periods: [
        { periodNo: 1, startTime: "08:30 AM", endTime: "10:00 AM", subject: "Physics", teacherId: "TCH101", teacherName: "Prof. Alok Gupta", room: "Room 204 (Hall A)" },
        { periodNo: 2, startTime: "10:15 AM", endTime: "11:45 AM", subject: "Mathematics", teacherId: "TCH103", teacherName: "Er. Vivek Rastogi", room: "Room 204 (Hall A)" },
        { periodNo: 3, startTime: "12:00 PM", endTime: "01:30 PM", subject: "Chemistry", teacherId: "TCH102", teacherName: "Dr. Sunita Mehta", room: "Room 204 (Hall A)" },
        { periodNo: 4, startTime: "02:15 PM", endTime: "03:45 PM", subject: "Doubt Clinic & Self-Study", teacherId: "TCH101", teacherName: "Faculty Panel", room: "Library Hall" }
      ]
    }
  },
  notifications: {
    "notif_001": {
      id: "notif_001",
      recipientId: "STU202601",
      category: "RESULTS",
      title: "Test Result Published",
      body: "Your result for All India Test Series (AITS-04) is now available. Score: 264/300 (88.0%).",
      linkedId: "t_001",
      isRead: false,
      timestamp: "2026-11-22T14:35:00Z"
    },
    "notif_002": {
      id: "notif_002",
      recipientId: "STU202601",
      category: "HOMEWORK",
      title: "New Homework Assigned: Physics",
      body: "Prof. Alok Gupta assigned Rotational Dynamics DPP 04 due on Dec 1, 2026.",
      linkedId: "hw_001",
      isRead: true,
      timestamp: "2026-11-28T11:05:00Z"
    },
    "notif_003": {
      id: "notif_003",
      recipientId: "STU202601",
      category: "ANNOUNCEMENT",
      title: "Important Notice: Doubt Clearing Sessions",
      body: "Special 1-on-1 doubt clearing schedule announced for IIT-JEE aspirants.",
      linkedId: "ann_001",
      isRead: false,
      timestamp: "2026-11-27T08:05:00Z"
    }
  },
  audit_trail: {
    "aud_001": {
      id: "aud_001",
      actorId: "ADM001",
      actorName: "Dr. R. K. Sharma",
      action: "SYSTEM_INITIALIZE",
      affectedRecord: "Core Setup & Permissions",
      timestamp: new Date().toISOString(),
      details: "Institute platform initialized with default classes and roles."
    },
    "aud_002": {
      id: "aud_002",
      actorId: "TCH101",
      actorName: "Prof. Alok Gupta",
      action: "ATTENDANCE_SUBMIT",
      affectedRecord: "rec_20261128_12th_b_12_jee",
      timestamp: "2026-11-28T09:15:00Z",
      details: "Attendance submitted for Class 12th Batch JEE-Target."
    }
  },
  role_permissions: {
    "STUDENT": {
      canViewPersonalProfile: true,
      canViewOwnAttendance: true,
      canViewOwnResults: true,
      canViewAnnouncements: true,
      canViewTimetable: true,
      canViewHomework: true,
      canSubmitHomework: false, // Explicitly false for V1 per PRD
      canBrowseStudentDirectory: false // Explicitly false for student privacy per PRD
    },
    "TEACHER": {
      canMarkAttendance: true,
      canEditAttendance: true,
      canCreateTests: true,
      canPublishResults: true,
      canPublishHomework: true,
      canPublishAnnouncements: true,
      canViewStudentDirectory: true
    },
    "RECEPTION": {
      canManageStudents: true,
      canManageTeachers: true,
      canPublishAnnouncements: true,
      canManageTimetables: true,
      canViewAttendance: true,
      canViewResults: true
    },
    "ADMIN": {
      canManageUsers: true,
      canAssignRoles: true,
      canConfigurePermissions: true,
      canViewAuditTrail: true,
      canRevokeSessions: true,
      canManageInstituteSettings: true
    }
  }
};

const payload = JSON.stringify(seedData);

const req = https.request(`${DB_URL}/.json`, {
  method: 'PUT',
  headers: {
    'Content-Type': 'application/json',
    'Content-Length': Buffer.byteLength(payload)
  }
}, (res) => {
  console.log(`Firebase PUT Status: ${res.statusCode}`);
  let responseBody = '';
  res.on('data', (chunk) => { responseBody += chunk; });
  res.on('end', () => {
    console.log('Seed response:', responseBody.substring(0, 200) + '...');
  });
});

req.on('error', (e) => {
  console.error(`Problem with request: ${e.message}`);
});

req.write(payload);
req.end();
