package com.mytests.spring.kotlinDSL

import com.mytests.spring.kotlinDSL.constpath.ConstPathController
import com.mytests.spring.kotlinDSL.inspections.DependsOnMissingBean
import com.mytests.spring.kotlinDSL.inspections.LookupSamples
import com.mytests.spring.kotlinDSL.inspections.ScheduledMissingScheduler
import com.mytests.spring.kotlinDSL.scheduling.SchedulingConfiguration
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.cache.CacheManager
import org.springframework.cache.interceptor.CacheResolver
import org.springframework.context.ApplicationContext
import org.springframework.test.context.ActiveProfiles
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

// Runtime answers for the inspection cases S25-S29 of the IDE CLI, found without `ide`.
@SpringBootTest
@ActiveProfiles("p2")
class InspectionSamplesRuntimeTests {

    @Autowired private lateinit var context: ApplicationContext

    // IDEA-388931: sampleCacheManager is no CacheResolver; the control sampleCacheResolver is one
    @Test
    fun onlyTheControlIsACacheResolver() {
        assertIs<CacheManager>(context.getBean("sampleCacheManager"))
        assertTrue(context.getBean("sampleCacheManager") !is CacheResolver)
        assertIs<CacheResolver>(context.getBean("sampleCacheResolver"))
    }

    // IDEA-389045: the lookup of constPathController as PlacedBeanA fails with a ClassCastException; the control returns the bean
    @Test
    fun lookupWorksOnlyForTheMatchingType() {
        val samples = context.getBean(LookupSamples::class.java)
        assertIs<ConstPathController>(samples.rightType())
        assertFailsWith<ClassCastException> { samples.wrongType() }
    }

    // IDEA-388938 and IDEA-382831: the broken samples stay out under their profiles; the controls are beans
    @Test
    fun brokenSamplesAreInactiveAndControlsAreBeans() {
        assertTrue(!context.containsBean("dependsOnMissingBean"))
        assertTrue(!context.containsBean("scheduledMissingScheduler"))
        assertTrue(context.containsBean("dependsOnExistingBean"))
        assertTrue(context.containsBean("scheduledExistingScheduler"))
    }

    // IDEA-388938: with its profile, @DependsOn("nonExistentBean") stops the context
    @Test
    fun dependsOnMissingBeanFailsTheContext() {
        ApplicationContextRunner()
            .withPropertyValues("spring.profiles.active=depends-on-sample")
            .withUserConfiguration(DependsOnMissingBean::class.java)
            .run { context ->
                val failure = assertNotNull(context.startupFailure)
                assertTrue(generateSequence(failure) { it.cause }.any { "nonExistentBean" in (it.message ?: "") }, failure.toString())
            }
    }

    // IDEA-382831: with its profile, scheduler = "nonExistentScheduler" stops the context
    @Test
    fun scheduledMissingSchedulerFailsTheContext() {
        ApplicationContextRunner()
            .withPropertyValues("spring.profiles.active=scheduler-sample")
            .withUserConfiguration(SchedulingConfiguration::class.java, ScheduledMissingScheduler::class.java)
            .run { context ->
                val failure = assertNotNull(context.startupFailure)
                assertTrue(generateSequence(failure) { it.cause }.any { "nonExistentScheduler" in (it.message ?: "") }, failure.toString())
            }
    }
}
