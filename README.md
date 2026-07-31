Volt EV Companion ⚡️🏍️
Volt EV Companion is a modern, high-performance Android application designed for electric vehicle owners. Built with Jetpack Compose, the app provides a seamless interface to monitor vehicle health, track trips, manage security, and navigate to your bike with precision.
📱 Features
1. Unified Home Dashboard
•
Real-time Battery Monitoring: Circular progress indicator showing charge percentage and estimated remaining range.
•
Drive Mode Selector: Instantly switch between Eco, Normal, and Sport modes with dynamic speed limit feedback.
•
Quick Controls: Remote access to vehicle functions like Flash Lights and Sound Horn.
•
System Status: At-a-glance view of GPS connectivity, motor readiness, network state, and battery temperature.
2. Intelligent Location & Tracking
•
Google Maps Integration: Live tracking of both the user and the vehicle.
•
Find My Bike: One-tap camera animation that zooms directly into the bike's current location.
•
Smart Routing: Fetches the most efficient walking path using the OSRM API, displayed with a custom technical dashed polyline.
•
Reverse Geocoding: Integration with the Nominatim API to convert coordinates into readable neighborhood names (e.g., "Salt Lake Sector V").
•
Persistent Bottom Sheet: A swipeable dashboard that provides navigation info (distance in km, reach time) without obscuring the map.
3. Trip Analytics
•
Dynamic Statistics: Toggle between Daily, Weekly, and Monthly views to see aggregated data.
•
Custom Data Visualization: A bespoke Canvas-drawn graph representing distance traveled over time.
•
Historical Log: Detailed list of recent trips including duration, distance, and battery efficiency (Wh/km).
•
Automated Summaries: Real-time calculation of total lifetime distance and ride hours.
4. Advanced Settings & Security
•
Safety Controls: Set hard speed limits and regenerative braking intensity levels.
•
Security: Toggle Biometric Authentication (Fingerprint/Face Unlock) and anti-theft alerts.
•
Smart Charging: Schedule charging sessions (Start/End times) and set charge percentage limits to prolong battery health.
🛠 Tech Stack
•
Language: Kotlin
•
UI Framework: Jetpack Compose (100%)
•
Architecture: MVVM (Model-View-ViewModel) + Clean Architecture
•
Asynchronous Programming: Kotlin Coroutines & Flow
•
Local Storage:
◦
Room Database: For persistent trip history and logs.
◦
DataStore: For managing user preferences and settings.
•
Networking: Retrofit & Gson for OSRM Routing and Nominatim Geocoding.
•
Maps: Google Maps SDK with Maps Compose library.
•
Dependency Management: Gradle (Version Catalog/Kotlin DSL).
•
Logging: Timber.
🏗 Architecture Highlights
The project follows Clean Architecture principles to ensure scalability and testability:
•
View: Composable functions that react to state changes in the ViewModel.


•
ViewModel: Manages UI state using MutableStateFlow and handles business logic (e.g., unit conversions, statistics calculation).
•
Repository Pattern: Abstracts data sources (Network vs. Local Database), providing a clean API to the ViewModel.
•
UX Optimization:
◦
Resolved gesture conflicts between HorizontalPager and GoogleMap by dynamically disabling pager swipes on the map screen.
◦
Implemented BottomSheetScaffold for a native, interactive navigation experience.
📸 Screenshots

<img width="720" height="1600" alt="WhatsApp Image 2026-07-31 at 12 55 50 PM (1)" src="https://github.com/user-attachments/assets/aaa82471-c210-4c81-bfa3-7f85f86d9965" />
<img width="720" height="1600" alt="WhatsApp Image 2026-07-31 at 12 55 50 PM (2)" src="https://github.com/user-attachments/assets/ef96dd10-c087-4f6b-8186-233f3a8f1234" />
<img width="720" height="1600" alt="WhatsApp Image 2026-07-31 at 12 55 51 PM" src="https://github.com/user-attachments/assets/e0ca83be-bd52-4717-8e90-8c262ad4eeb9" />
<img width="720" height="1600" alt="WhatsApp Image 2026-07-31 at 12 55 50 PM" src="https://github.com/user-attachments/assets/7c31d33f-87f8-49f7-a25c-ddd1d7f79926" />
<img width="720" height="1600" alt="WhatsApp Image 2026-07-31 at 12 55 49 PM" src="https://github.com/user-attachments/assets/bfd6e367-0d56-4d8b-a377-aaf8ba4c7d4e" />
📄 License
This project is licensed under the MIT License - see the LICENSE file for details.
