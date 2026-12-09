package com.mytests.spring.kotlinDSL.transitive

import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import

// imports only CoreBeans; BusinessBeans is reached through it
@Configuration
@Import(CoreBeans::class)
class TransitiveRegistrarConfiguration
