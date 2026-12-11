package com.mytests.spring.kotlinDSL.inspections

import org.springframework.context.annotation.DependsOn
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

// IDEA-388938: @DependsOn names a bean that does not exist.
// The profile keeps it out of the running context, where Spring would refuse it.
@Component
@Profile("depends-on-sample")
@DependsOn("nonExistentBean")
class DependsOnMissingBean

// The control: constPathController exists.
@Component
@DependsOn("constPathController")
class DependsOnExistingBean
