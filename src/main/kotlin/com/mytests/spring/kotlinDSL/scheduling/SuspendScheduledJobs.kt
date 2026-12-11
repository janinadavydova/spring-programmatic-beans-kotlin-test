package com.mytests.spring.kotlinDSL.scheduling

import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

// IDEA-385168: a suspending @Scheduled function takes no argument in Kotlin, only a Continuation in the bytecode.
@Configuration
@EnableScheduling
class SchedulingConfiguration

@Component
class SuspendScheduledJobs {
    @Scheduled(fixedDelay = 60_000)
    suspend fun refresh() {
    }
}
