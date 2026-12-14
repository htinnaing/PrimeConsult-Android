# PrimeConsult-Android

PrimeConsult is an Android-based **Academic Consultation Management System** designed to streamline communication, appointment booking, and schedule management between students and lecturers.

## Features

- **User Authentication:** Secure email/password login and registration powered by **Firebase Authentication**.
- **Role-Based Access Control (RBAC):** Supports distinct user roles (**Student** and **Lecturer**) stored in **Cloud Firestore**.
- **Student Dashboard:**
  - Book consultation sessions with lecturers.
  - View booked appointments.
- **Lecturer Dashboard:**
  - View incoming consultation requests.
  - Manage availability schedule and hours.
- **Modern Android Architecture:** Built with Java, Material Design components, View Binding / Android views, and Kotlin/Java interoperability following modern Android best practices.

## Tech Stack

- **Language:** Java
- **Backend & Database:** Firebase Authentication & Cloud Firestore
- **UI:** Material Design 3, ConstraintLayout, ScrollView
- **Min SDK:** 24
- **Target SDK:** 37

## Getting Started

1. Clone the repository.
2. Add your `google-services.json` file from Firebase Console into the `app/` directory.
3. Open the project in Android Studio (Jellyfish or newer).
4. Run Gradle Sync and deploy to an emulator or physical device.
