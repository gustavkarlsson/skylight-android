package se.gustavkarlsson.skylight.android.lib.okhttp

import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import me.tatarka.inject.annotations.Scope
import okhttp3.OkHttpClient
import kotlin.annotation.AnnotationTarget.CLASS
import kotlin.annotation.AnnotationTarget.FUNCTION
import kotlin.annotation.AnnotationTarget.PROPERTY_GETTER
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

@Component
@OkHttpScope
public abstract class OkHttpComponent {

    public abstract val okHttpClient: OkHttpClient

    @Provides
    @OkHttpScope
    internal fun okHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(TIMEOUT)
            .readTimeout(TIMEOUT)
            .writeTimeout(TIMEOUT)
            .build()

    public companion object {
        public val instance: OkHttpComponent = OkHttpComponent::class.create()
    }
}

private val TIMEOUT = 30.seconds.toJavaDuration()

@Scope
@Target(CLASS, FUNCTION, PROPERTY_GETTER)
private annotation class OkHttpScope
