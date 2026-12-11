package com.mytests.spring.kotlinDSL.inspections

import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service

// IDEA-388935: a proxy cannot intercept a private function, so @Cacheable on it has no effect.
@Service
class CacheablePrivateSamples {
    fun load(): String = hidden()

    @Cacheable("samples")
    private fun hidden(): String = "hidden"

    // The control: a public function.
    @Cacheable("samples")
    fun visible(): String = "visible"
}
