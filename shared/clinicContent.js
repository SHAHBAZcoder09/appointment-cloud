// Shared demo content for the richer N4 Clinic frontends.
// Everything here is sample copy for the course demo, not medical advice.

export const clinic = {
  name: 'N4 Clinic',
  tagline: 'Neighbourhood care, modern rhythm.',
  address: '24 Wellness Avenue, Suite 300',
  city: 'Riverside District',
  phone: '(555) 010-2040',
  email: 'hello@n4clinic.demo',
  emergency: 'For a medical emergency, call your local emergency number immediately.',
  hours: [
    { day: 'Monday – Friday', time: '08:00 – 20:00' },
    { day: 'Saturday', time: '09:00 – 18:00' },
    { day: 'Sunday', time: '10:00 – 16:00' },
    { day: 'Pharmacy pickup', time: '09:00 – 19:00' }
  ]
}

export const services = [
  {
    icon: 'heart',
    title: 'Cardiology',
    text: 'A calm place to review blood pressure, chest discomfort, rhythm concerns, and long-term heart health. The cardiology desk connects every visit to the same appointment record, so the next conversation starts with context.',
    points: ['Blood pressure review', 'Heart health follow-up', 'Medication checks']
  },
  {
    icon: 'spark',
    title: 'Dermatology',
    text: 'Skin, hair, and nail concerns are reviewed with a practical plan you can follow at home. Photos and notes stay with the visit, and prescriptions move straight to the pharmacy queue when something needs to be prepared.',
    points: ['Rashes and irritation', 'Acne and skin care', 'Prescription review']
  },
  {
    icon: 'baby',
    title: 'Pediatrics',
    text: 'A gentler clinic flow for children and worried parents. Appointments include room for questions, clear dosage instructions, and a printable visit summary so the plan is easy to remember later.',
    points: ['Child wellness visits', 'Fever and infections', 'Parent guidance']
  },
  {
    icon: 'brain',
    title: 'Neurology',
    text: 'Support for headaches, dizziness, nerve pain, and other neurological symptoms. The care team documents the visit in plain language and keeps follow-up steps visible in the patient portal.',
    points: ['Headache review', 'Dizziness and balance', 'Follow-up planning']
  },
  {
    icon: 'bone',
    title: 'Orthopedics',
    text: 'Joint, muscle, and mobility concerns reviewed with a focus on safe movement. The clinic records the assessment, the plan, and any medicine or imaging follow-up in one place.',
    points: ['Joint and back pain', 'Sports injuries', 'Mobility plans']
  },
  {
    icon: 'eye',
    title: 'Ophthalmology',
    text: 'Eye comfort, vision changes, and routine eye health checks. Visit notes and prescriptions are kept together so the next appointment can pick up where the last one stopped.',
    points: ['Vision changes', 'Eye irritation', 'Routine checks']
  },
  {
    icon: 'stethoscope',
    title: 'General Medicine',
    text: 'The front door for everyday health concerns, preventive advice, and referrals. General medicine ties the other departments together and helps patients choose the right next step.',
    points: ['Everyday symptoms', 'Preventive advice', 'Specialist referrals']
  },
  {
    icon: 'pill',
    title: 'Pharmacy',
    text: 'A review and pickup desk for prescriptions and medicine orders. Pharmacists can approve, reject with a reason, reserve stock, prepare an order, and mark it collected, with the status visible to the patient.',
    points: ['Prescription review', 'Stock reservation', 'Pickup orders']
  }
]

export const doctors = [
  {
    name: 'Dr. Malik',
    department: 'Cardiology',
    initials: 'DM',
    bio: 'Leads the cardiology clinic with a focus on clear explanations, steady follow-up, and practical daily habits.',
    availability: 'Mon–Wed · 09:00–11:00'
  },
  {
    name: 'Dr. Sharry',
    department: 'Dermatology',
    initials: 'DS',
    bio: 'Works through skin and hair concerns with simple routines and honest expectations about what will take time.',
    availability: 'Mon–Fri · 14:00–16:00'
  },
  {
    name: 'Dr. Nasir',
    department: 'Pediatrics',
    initials: 'DN',
    bio: 'A patient, parent-friendly pediatric desk for everyday childhood illnesses, growth questions, and prevention.',
    availability: 'Tue–Thu · 09:00–11:00'
  },
  {
    name: 'Dr. Ayesha Khan',
    department: 'Neurology',
    initials: 'AK',
    bio: 'Reviews headaches, dizziness, and nerve symptoms with careful listening and a clear follow-up plan.',
    availability: 'Wed–Fri · 14:00–16:00'
  },
  {
    name: 'Dr. Bilal Raza',
    department: 'Orthopedics',
    initials: 'BR',
    bio: 'Helps patients return to comfortable movement with practical rehab advice and realistic milestones.',
    availability: 'Mon–Thu · 09:00–11:00'
  },
  {
    name: 'Dr. Omar Farooq',
    department: 'Ophthalmology',
    initials: 'OF',
    bio: 'Routine eye health, vision changes, and eye comfort, with notes that are easy for the next visit to follow.',
    availability: 'Tue–Fri · 14:00–16:00'
  }
]

export const howItWorks = [
  {
    icon: 'users',
    title: 'Create your profile',
    text: 'Register once with your name, phone, and a strong password. The portal keeps your visits, prescriptions, and pharmacy orders in one account.'
  },
  {
    icon: 'calendar',
    title: 'Choose a specialist',
    text: 'Search by doctor or department, compare the next available slots, and book the time that fits your day. The slot is reserved before the confirmation appears.'
  },
  {
    icon: 'stethoscope',
    title: 'Visit the clinic',
    text: 'The doctor opens your visit, completes the consultation, and issues a prescription when medicine is needed. The record is updated immediately.'
  },
  {
    icon: 'pill',
    title: 'Follow the plan',
    text: 'The pharmacist reviews the prescription, prepares a pickup order, and updates the status. You can follow every step from the patient portal.'
  }
]

export const trustBadges = [
  { icon: 'shield', title: 'Role-based access', text: 'Patients, doctors, pharmacists, and admins see different workspaces.' },
  { icon: 'lock', title: 'Hashed passwords', text: 'Passwords use PBKDF2 with a per-user salt and 120,000 iterations.' },
  { icon: 'file', title: 'Audit events', text: 'Login and gateway requests are written to the container audit log.' },
  { icon: 'calendar', title: '24-hour sessions', text: 'JWTs carry an issuer, audience, not-before time, and expiry.' },
  { icon: 'activity', title: 'Resilient routing', text: 'Nacos discovery, Spring Cloud LoadBalancer, and Sentinel rules power the demo.' },
  { icon: 'users', title: 'Four connected portals', text: 'The patient, doctor, pharmacy, and admin views share one clinic record.' }
]

export const healthTips = [
  {
    icon: 'drop',
    title: 'Drink before you feel thirsty',
    text: 'Keep water nearby through the day, especially during hot weather or a busy clinic day. Small, regular sips are easier than one large glass at night.'
  },
  {
    icon: 'moon',
    title: 'Protect your sleep window',
    text: 'A consistent bedtime helps more than a perfect routine. Dim screens in the last hour and give yourself a quiet landing zone before sleep.'
  },
  {
    icon: 'sun',
    title: 'Plan for seasonal allergies',
    text: 'Check the pollen count before a long outdoor block, keep windows closed on high-count days, and ask a clinician before starting a new medicine.'
  },
  {
    icon: 'check',
    title: 'Keep hands and surfaces simple',
    text: 'Wash your hands before meals and after travel. Regular soap and water do more than a complicated routine, and it takes less time.'
  },
  {
    icon: 'eye',
    title: 'Give your eyes a screen break',
    text: 'Look at something far away for twenty seconds every twenty minutes. A short walk or a glass of water is an easy way to reset.'
  },
  {
    icon: 'calendar',
    title: 'Do not wait for a crisis',
    text: 'A routine check-up is a good place to review blood pressure, sleep, stress, and any medicine you are already taking. Book early instead of urgent.'
  }
]

export const faqs = [
  {
    q: 'How do I book an appointment?',
    a: 'Create a patient account, open Specialists, choose a department or search for a doctor, and pick an available slot. The confirmation includes an appointment number and a printable receipt.'
  },
  {
    q: 'Can I cancel or change a booking?',
    a: 'Open My Bookings, find the active appointment, and cancel it. The slot is released for another patient. A reschedule action is a natural next step for the project.'
  },
  {
    q: 'How does the prescription flow work?',
    a: 'After a completed visit, the doctor issues a prescription with the medicine, dose, times per day, duration, and quantity. The pharmacist reviews it and either approves it or rejects it with a reason.'
  },
  {
    q: 'How do I pick up medicine?',
    a: 'When a prescription is approved, open Pharmacy and place a pickup order. The pharmacist reserves stock, marks the order ready, and dispenses it at the counter.'
  },
  {
    q: 'Is this a real clinic?',
    a: 'No. N4 Clinic is a course demo. The names, doctors, schedules, prices, and feedback are sample data for showing the full-stack flow.'
  },
  {
    q: 'Is my data private?',
    a: 'The demo runs on the laptop that starts Docker and binds its ports to localhost. It uses demo accounts and a shared course database, so do not enter real medical or personal information.'
  },
  {
    q: 'Do I need a different account for each portal?',
    a: 'No. One account has one role. Patients use the patient portal, doctors use the doctor portal, pharmacists use the pharmacy portal, and clinic admins use the admin console.'
  }
]

export const testimonials = [
  {
    quote: 'The booking flow was short enough to finish between classes. I could see the doctor, the time, and the fee before confirming.',
    name: 'Sara A.',
    role: 'Demo patient'
  },
  {
    quote: 'The prescription page showed the dose and the pickup status together. I did not have to call the clinic to ask what happened next.',
    name: 'Ahmed K.',
    role: 'Demo patient'
  },
  {
    quote: 'The review queue is clear about what is waiting, what is ready, and what has already been dispensed. That is the part I check first.',
    name: 'Nadia R.',
    role: 'Demo pharmacist'
  }
]

export const notices = [
  {
    tag: 'Booking',
    title: 'Clinic booking is open',
    text: 'Same-day and upcoming specialist slots are visible in the patient portal. The booking switch and notice are read from Nacos config.'
  },
  {
    tag: 'Pharmacy',
    title: 'Pickup counter hours',
    text: 'The pharmacy counter is open from 09:00 to 19:00. Approved prescriptions can be ordered from the patient portal before pickup.'
  },
  {
    tag: 'Season',
    title: 'A calmer allergy season',
    text: 'If seasonal allergies are affecting sleep or work, book a general medicine or dermatology review instead of waiting for symptoms to settle.'
  },
  {
    tag: 'Demo',
    title: 'Sample data only',
    text: 'This is a course demo with shared sample records. Do not use the portal for real appointments, prescriptions, or personal health information.'
  }
]

export const contact = {
  ...clinic,
  note: 'The clinic address, phone number, email, and hours are sample content for the demo.'
}

export const publicNavLinks = [
  { href: '#services', label: 'Services' },
  { href: '#doctors', label: 'Doctors' },
  { href: '#how', label: 'How it works' },
  { href: '#faq', label: 'FAQ' },
  { href: '#contact', label: 'Contact' }
]

export const roleContent = {
  patient: {
    eyebrow: 'Patient portal',
    title: 'Care that fits your day.',
    intro: 'Book a specialist, keep the confirmation, follow a prescription, and track a pharmacy pickup from one calm workspace. The public page below shows what the clinic offers before you sign in.',
    primary: 'Sign in to book',
    secondary: 'Explore services',
    highlights: [
      'Search by doctor or department',
      'See the next open slot before booking',
      'Keep the receipt and prescription history',
      'Follow pharmacy pickup status'
    ]
  },
  admin: {
    eyebrow: 'Admin console',
    title: 'Run the clinic day, not the spreadsheet.',
    intro: 'One operations desk for bookings, doctor schedules, medicine stock, prescriptions, and the Spring Cloud Alibaba checks used in the course demo.',
    primary: 'Sign in to the console',
    secondary: 'See what is inside',
    highlights: [
      'Live booking feed and force cancel',
      'Specialist schedules and slots',
      'Medicine stock and pharmacy queue',
      'Gateway, Nacos, Sentinel, and load-balancer tests'
    ]
  },
  doctor: {
    eyebrow: 'Doctor portal',
    title: 'A clearer clinic day.',
    intro: 'See only your appointments, complete a visit, issue a prescription with structured dosage, and follow the pharmacist review without leaving the console.',
    primary: 'Sign in as a doctor',
    secondary: 'See the workflow',
    highlights: [
      'Only your own appointments',
      'Complete visits and issue prescriptions',
      'Edit a rejected prescription',
      'Follow pharmacy review and pickup'
    ]
  },
  pharmacist: {
    eyebrow: 'Pharmacy desk',
    title: 'Review, prepare, and hand over.',
    intro: 'A focused queue for prescriptions, stock reservations, pickup orders, and dispensing. Every action is tied to the same patient and prescription record.',
    primary: 'Sign in to the pharmacy',
    secondary: 'See the workflow',
    highlights: [
      'Approve or reject with a reason',
      'Reserve stock before pickup',
      'Mark orders ready and dispensed',
      'Release stock when an order is cancelled'
    ]
  }
}

export const dashboardContent = {
  patient: {
    eyebrow: 'Your care snapshot',
    title: 'Everything in one view.',
    intro: 'A quick look at the next visit, active bookings, prescriptions, and pharmacy orders. Use the quick actions to move without hunting through the navigation.',
    workflow: [
      { icon: 'calendar', title: 'Book a specialist', text: 'Choose a department, compare slots, and confirm.' },
      { icon: 'stethoscope', title: 'Visit the clinic', text: 'The doctor completes the visit and updates the record.' },
      { icon: 'pill', title: 'Follow the plan', text: 'Track the prescription and pharmacy pickup status.' }
    ]
  },
  admin: {
    eyebrow: 'Clinic operations',
    title: 'The day at a glance.',
    intro: 'Bookings, schedules, stock, and resilience checks are connected. Start with the numbers, then jump into the workspace that needs attention.',
    workflow: [
      { icon: 'calendar', title: 'Watch the booking feed', text: 'See new bookings and release a slot when needed.' },
      { icon: 'users', title: 'Keep schedules healthy', text: 'Add specialists and monitor remaining slots.' },
      { icon: 'pill', title: 'Check the pharmacy', text: 'Review stock, prescriptions, and pickup orders.' }
    ]
  },
  doctor: {
    eyebrow: 'Clinical workspace',
    title: 'Your list, your next step.',
    intro: 'The console keeps the appointment, the visit, the prescription, and the pharmacist response together. Start with the next booked patient and work down the list.',
    workflow: [
      { icon: 'check', title: 'Complete the visit', text: 'Confirm the consultation before prescribing.' },
      { icon: 'file', title: 'Issue the prescription', text: 'Add medicine, dose, times per day, and duration.' },
      { icon: 'pill', title: 'Follow the review', text: 'See approval, rejection, and pickup status.' }
    ]
  },
  pharmacist: {
    eyebrow: 'Pharmacy workspace',
    title: 'Clear the queue safely.',
    intro: 'Review what is waiting, check the medicine and dose, then move the order through reservation, readiness, and dispensing. The stock count follows every step.',
    workflow: [
      { icon: 'file', title: 'Review the prescription', text: 'Approve it or reject it with a clear reason.' },
      { icon: 'pill', title: 'Reserve the stock', text: 'The order reserves medicine before pickup.' },
      { icon: 'check', title: 'Dispense and release', text: 'Dispensing deducts stock; cancelling releases it.' }
    ]
  }
}
