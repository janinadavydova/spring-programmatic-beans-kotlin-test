package com.mytests.spring.kotlinDSL.inspections

import com.mytests.spring.kotlinDSL.constpath.ConstPathController
import com.mytests.spring.placedscan.PlacedBeanA
import org.springframework.beans.factory.annotation.Lookup
import org.springframework.stereotype.Component

// IDEA-389045: the bean constPathController exists, but it is no PlacedBeanA.
@Component
abstract class LookupSamples {
    @Lookup("constPathController")
    abstract fun wrongType(): PlacedBeanA

    // The control: the bean and the return type match.
    @Lookup("constPathController")
    abstract fun rightType(): ConstPathController
}
