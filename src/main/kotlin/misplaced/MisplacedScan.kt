package com.mytests.spring.misplacedscan

import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component

// IDEA-176032: the package of this file does not match its folder, which Kotlin allows.
@Configuration
@ComponentScan
class MisplacedScanConfiguration

@Component
class MisplacedBeanA

@Component
class MisplacedBeanB(val misplacedBeanA: MisplacedBeanA)
