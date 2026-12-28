package com.jkrdinnovations.carex.data

import com.jkrdinnovations.carex.BuildConfig

/**
 * Immutable authorized identity constants for JK RD INNOVATIONS / JK LABS TN-57.
 * Consumed strictly by Menu -> JK LABS TN-57 modal and Privacy Policy disclosures.
 * Do NOT surface partner or investor content on Home X, Clean X, Scan X, Boost X, Cool X, Run X, or Report X.
 */
object CareXBrandConstants {
    const val APP_VERSION_NAME: String = BuildConfig.VERSION_NAME
    const val APP_VERSION_CODE: Int = BuildConfig.VERSION_CODE
    val APP_VERSION_LABEL: String = "v$APP_VERSION_NAME (Build $APP_VERSION_CODE)"

    const val ENTERPRISE_NAME = "JK RD INNOVATIONS"
    const val ENTERPRISE_DETAIL = "JK RD INNOVATIONS (Sole Proprietorship, Dindigul, Tamil Nadu)"
    const val ENTERPRISE_WEB_DISPLAY = "www.jkrdinnovations.com"
    const val ENTERPRISE_WEB_URL = "https://www.jkrdinnovations.com"
    const val PRIVACY_POLICY_DISPLAY = "www.jkrdinnovations.com/carex/privacy-policy"
    const val PRIVACY_POLICY_URL = "https://www.jkrdinnovations.com/carex/privacy-policy"
    const val TRADE_BRAND = "JK LABS TN-57"
    const val FOUNDER = "K. Jeyakumar (JK)"
    const val CONTACT_EMAIL = "jkrdinnovations@gmail.com"
    const val CONTACT_PHONE = "+91 96006 64452"
    const val CONTACT_PHONE_URI = "tel:+919600664452"
    const val CONTACT_EMAIL_URI = "mailto:jkrdinnovations@gmail.com"
    const val SUPPORT_EMAIL_URI = "mailto:jkrdinnovations@gmail.com?subject=Care%20X%20Support"

    const val UDYAM_REG = "UDYAM-TN-06-0132842"
    const val GST_REG = "33QWZPK3870D1ZS"
    const val DUNS_REG = "310229458"
    const val REGISTRATIONS_LINE = "Udyam $UDYAM_REG | GST $GST_REG | D-U-N-S $DUNS_REG"

    const val PARTNER_NAME = "Chevalier Academy Matric Higher Secondary School"
    const val PARTNER_WEB_DISPLAY = "www.chevalieracademydgl.in"
    const val PARTNER_WEB_URL = "https://www.chevalieracademydgl.in"
    const val PARTNER_PLAY_PACKAGE = "com.jkrdinnovations.chevalieracademy"
    const val PARTNER_PLAY_URL = "https://play.google.com/store/apps/details?id=$PARTNER_PLAY_PACKAGE"

    const val OPEN_CALL_PROMISE =
        "Care X is 100% free globally. Built for long-term trust and sustainable growth, we welcome strategic partners who share our standards for honest engineering."

    const val DOSSIER_TAGLINE =
        "Engineering reliable, privacy-first Android utilities and institutional digital platforms from Dindigul, Tamil Nadu."

    const val HONEST_SCOPE_NOTE =
        "Strictly truthful record: this dossier lists only verified live and release-ready deliverables. Internal prototypes and unshipped builds are intentionally excluded from completed claims."

    val VALUE_PILLARS = listOf(
        "Verified Legal Standing" to "Registered MSME proprietorship with active Udyam, GST, and D-U-N-S credentials.",
        "Zero-Compromise Engineering" to "Real on-device APIs, transparent data safety, zero tracking SDKs, and disciplined release hygiene.",
        "End-to-End Institutional Delivery" to "Proven ability to take real-world platforms from architecture to live web and Google Play launches.",
    )

    val PARTNERSHIP_TRACKS = listOf(
        "Investment Partners" to "Long-horizon capital partners interested in scaling privacy-first mobile utilities and institutional software.",
        "Digital & Institutional Partners" to "Schools, academies, and organizations seeking custom digital ecosystems backed by reliable local support.",
        "Technical & Support Collaborators" to "Android engineers, QA specialists, and designers aligned with honest, maintainable craftsmanship.",
    )
}
