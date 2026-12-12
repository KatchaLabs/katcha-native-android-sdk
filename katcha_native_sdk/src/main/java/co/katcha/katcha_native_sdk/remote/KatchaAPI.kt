package co.katcha.katcha_native_sdk.remote

class KatchaAPI(val siteKey: String, val domain: String, apiBaseUrl: String) {
    val apiBaseUrl: String = apiBaseUrl.trimEnd('/') + "/"

    init {
        val endpoint = java.net.URI(this.apiBaseUrl)
        require(endpoint.scheme == "https" && endpoint.host != null && endpoint.userInfo == null) {
            "Configure the full Katcha native API base URL"
        }
    }

    fun getImageUrl(resourceId: String) : String {
        return "${apiBaseUrl}images/${resourceId}"
    }

    fun getOriginalImageUrl(resourceId: String) : String {
        return "${apiBaseUrl}puzzles/${siteKey}/:original_image_id/${resourceId}"
    }

    fun getVoiceUrl(resourceId: String) : String {
        return "${apiBaseUrl}voices/${resourceId}"
    }
}