package com.mytests.spring.kotlinDSL.constpath

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

const val BASE = "/api"

// mapping path mixed with a constant
// https://youtrack.jetbrains.com/issue/IDEA-390360
@RestController
class ConstPathController {
    @GetMapping(BASE + "/pets")
    fun pets(): String = "pets"
}
