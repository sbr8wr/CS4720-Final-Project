# CS4720-Final-Project
Final Project for Mobile App Development (CS 4720)
## Notes:
- Small known bugs:
- Logout button crashes the app, but it goes to the logout screen and then crashes.
- Login Sessions don't persist if app is closed
- Overpass API is still down, switched to Photon API
## Features Implemented: (95 XP)
- GPS Use (OSMDroid - Open Street Map Android for map to choose location)
- Camera Used in App
- API used (Switched from Overpass API after testing both Overpass-api.de and Overpass.private.coffee because they were both down to Photon API (photon.komoot.io))
- Google Sign in
- 3 Preferences (Dark mode, Map open by default, Default search radius)
## AI Usage:
- I had it help a lot with this project due to time constraints and somethings that I just didn't know how to do / implement.
- It helped a lot with converting the image from a bitmap into base64 so I could store it as a string in Firestore.
- It helped with UI elements
- Major usage in Debugging:
- Helped fix some issues with setting up tests so I could figure out what was causing issues when testing (through logcat reports)
- It helped set up communication between Firestore with app.
- It helped me set up PostDetails (the biggest issue was coming up with screen that changed based on each post.)
- It recommended using one ViewModel when I initially wanted to use a separate ViewModel for each screen.
- A big bug was issue updating HomeScreen and other screens with data from firestore, but it was a security rule issue.
