package com.mytests.spring.kotlinDSL.transitive

import org.springframework.beans.factory.BeanRegistrarDsl

// registered only transitively, through CoreBeans: register(registrar = businessBeans)
// https://youtrack.jetbrains.com/issue/IDEA-385281, https://youtrack.jetbrains.com/issue/IDEA-385283
internal class BusinessBeans : BeanRegistrarDsl({
    registerBean<BusinessFoo>()
})

open class BusinessFoo
