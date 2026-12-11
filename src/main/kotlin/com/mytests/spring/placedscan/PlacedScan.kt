package com.mytests.spring.placedscan

import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component

// The control of IDEA-176032: the same code in the folder of its package.
@Configuration
@ComponentScan
class PlacedScanConfiguration

@Component
class PlacedBeanA

@Component
class PlacedBeanB(val placedBeanA: PlacedBeanA)
