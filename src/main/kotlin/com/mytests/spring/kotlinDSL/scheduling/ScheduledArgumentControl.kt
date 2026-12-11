package com.mytests.spring.kotlinDSL.scheduling

import org.springframework.context.annotation.Profile
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

// The control of IDEA-385168: a @Scheduled function with a real argument.
// The profile keeps it out of the running context, where Spring would refuse it.
@Component
@Profile("scheduled-control")
class ScheduledArgumentControl {
    @Scheduled(fixedDelay = 60_000)
    fun refresh(reason: String) {
    }
}
