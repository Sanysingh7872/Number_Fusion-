package com.example.data

object LegalCopy {
    val privacyPolicy: String = """
        PRIVACY POLICY — Number Fusion: Merge & Evolve
        Effective Date: [INSERT EFFECTIVE DATE]
        Developer: [INSERT DEVELOPER / STUDIO NAME]
        Contact: [INSERT CONTACT EMAIL]

        1. Introduction
        Number Fusion: Merge & Evolve is designed as a privacy-first, offline-capable puzzle game. No account registration or sign-in is required to play.

        2. Information Collected
        In this offline development build (Stage 1), the game does NOT collect, transmit, or sell personal information to any developer server.

        3. Information Not Intentionally Collected
        We do not request or collect contacts, precise location, camera images, microphone audio, SMS messages, phone numbers, or payment credentials.

        4. Local Data Storage
        Your game progress, completed levels, stars, best scores, selected theme, audio settings, booster inventory, achievements, and daily challenge status are stored locally on your device using Android Room and DataStore Preferences. You may erase this data at any time via Settings → Reset Progress or by uninstalling the app.

        5. Advertising and Third-Party Services
        No advertising or analytics SDK is active in this Stage 1 offline build. If Google AdMob or another third-party SDK is integrated in a future release, this policy and the Google Play Data Safety form will be updated before publication to disclose SDK data practices, identifiers, and consent controls (including UMP where required).

        6. Children's Privacy
        Because this build collects no personal data directly, it is suitable for general audiences. Before integrating third-party advertising SDKs, configure child-directed and age-appropriate ad settings as required by applicable laws (such as COPPA and GDPR-K).

        7. Security & Policy Changes
        Stored game state is validated when loaded to guard against corruption. We may update this Privacy Policy before releasing new features or online services.

        8. Contact Information
        Questions? Email: [INSERT CONTACT EMAIL]
        Mailing Address (if required): [INSERT ADDRESS]
    """.trimIndent()

    val termsOfUse: String = """
        TERMS OF USE — Number Fusion: Merge & Evolve
        Developer: [INSERT DEVELOPER / STUDIO NAME]
        Contact: [INSERT CONTACT EMAIL]

        1. License
        You are granted a personal, non-exclusive, non-transferable license to play Number Fusion: Merge & Evolve on compatible Android devices.

        2. Virtual Coins & Boosters
        Coins and power-ups earned inside the game have no real-world monetary value and cannot be exchanged for cash or transferred outside the app.

        3. Offline Gameplay & Saves
        Game progress is saved locally on your device. Uninstalling the app or tapping Reset Progress may permanently delete local progress unless backed up by your device's operating system backup service.

        4. Fair Use & Updates
        Do not modify, redistribute, or reverse-engineer game binaries. Features, levels, and rewards may be refined in future updates.

        5. Disclaimer
        The app is provided "as is" without warranties of any kind to the fullest extent permitted by law.

        6. Contact
        For support or legal inquiries, contact [INSERT CONTACT EMAIL].
    """.trimIndent()
}
