package com.bsb.newmobile.corenetwork.interceptor

/**
 * Marks a Retrofit endpoint that must receive the activation token (from OTP verification)
 * as Bearer instead of the session token, e.g. create credentials & create MPIN.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class ActivationAuth

/**
 * Marks a Retrofit endpoint whose session-expired response must not trigger the
 * session renewal or the session-expired flow in [TokenRefreshInterceptor], e.g. logout, which
 * leaves the session anyway.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class IgnoreSessionExpiry

/**
 * Marks a Retrofit endpoint that must not receive the session Bearer token
 * from [SessionInterceptor], e.g. endpoints that send their own Basic auth.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class NoSessionAuth

/**
 * Marks a non-GET Retrofit endpoint that [ConnectivityInterceptor] may hold and repeat like a GET.
 * Only for calls that are safe to send twice: never a financial or user data change.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RetryOnConnectionLost
