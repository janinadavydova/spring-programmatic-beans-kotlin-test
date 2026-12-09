package com.mytests.spring.kotlinDSL.transitive

import org.springframework.beans.factory.BeanRegistrarDsl

// transitive registration: BusinessBeans and all its beans are registered through CoreBeans
class CoreBeans : BeanRegistrarDsl({
    register(registrar = businessBeans)

    registerBean<CoreFoo>()

    registerBean<CoreBar>(name = "coreBar") {
        CoreBar(coreFoo = bean<CoreFoo>(), businessFoo = bean<BusinessFoo>())
    }
})

private val businessBeans = BusinessBeans()

open class CoreFoo

class CoreBar(val coreFoo: CoreFoo, val businessFoo: BusinessFoo)
