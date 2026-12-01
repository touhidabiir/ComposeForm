package com.touhid.composeform.network.qualifier

import javax.inject.Qualifier

/**
 * The interceptor that answers requests with mocked responses. Provided by `:core:network-mock`,
 * which only the app's mock flavor includes, so in every other flavor this binding is absent and
 * `:core:network` sees an empty `Optional`.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MockInterceptor
