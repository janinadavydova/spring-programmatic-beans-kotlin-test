package com.mytests.spring.kotlinDSL.inspections

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.scheduling.TaskScheduler
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler
import org.springframework.stereotype.Component

// IDEA-382831: SpringScheduledMethodsInspection, a SpringBeanPointerResolveInspection, on the scheduler of @Scheduled.
@Configuration
class SchedulerSampleConfiguration {
    @Bean
    fun sampleTaskScheduler(): TaskScheduler = ThreadPoolTaskScheduler()
}

// The profile keeps it out of the running context, where Spring would refuse the missing scheduler.
@Component
@Profile("scheduler-sample")
class ScheduledMissingScheduler {
    @Scheduled(fixedDelay = 60_000, scheduler = "nonExistentScheduler")
    fun refresh() {
    }
}

// The control: sampleTaskScheduler exists and is a TaskScheduler.
@Component
class ScheduledExistingScheduler {
    @Scheduled(fixedDelay = 60_000, scheduler = "sampleTaskScheduler")
    fun refresh() {
    }
}
