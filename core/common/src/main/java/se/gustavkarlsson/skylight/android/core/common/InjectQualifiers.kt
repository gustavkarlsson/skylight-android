package se.gustavkarlsson.skylight.android.core.common

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
public annotation class Main

@Qualifier
@Retention(AnnotationRetention.BINARY)
public annotation class Io

@Qualifier
@Retention(AnnotationRetention.BINARY)
public annotation class Global

@Qualifier
@Retention(AnnotationRetention.BINARY)
public annotation class VersionCode

@Qualifier
@Retention(AnnotationRetention.BINARY)
public annotation class VersionName

@Qualifier
@Retention(AnnotationRetention.BINARY)
public annotation class VM
