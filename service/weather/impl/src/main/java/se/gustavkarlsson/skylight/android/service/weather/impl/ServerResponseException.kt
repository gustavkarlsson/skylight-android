package se.gustavkarlsson.skylight.android.service.weather.impl

// TODO Fix duplication with RetrofittedKpIndexProvider
internal class ServerResponseException(code: Int, body: String) : Exception("Server error $code. Body: $body")
