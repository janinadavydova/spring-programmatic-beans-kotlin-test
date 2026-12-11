package com.mytests.spring.kotlinDSL.autowiredctor

import com.mytests.spring.kotlinDSL.constpath.ConstPathController
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

// IDEA-363471: a Kotlin bean with one constructor needs no @Autowired on it.
@Service
class AutowiredCtorService @Autowired constructor(
    private val constPathController: ConstPathController,
)
