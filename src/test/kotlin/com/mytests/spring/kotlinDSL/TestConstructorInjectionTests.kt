package com.mytests.spring.kotlinDSL

import com.mytests.spring.kotlinDSL.constpath.ConstPathController
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import kotlin.test.assertEquals

// IDEA-390493: a test class gets a bean of the main sources through its constructor.
@SpringBootTest
@ActiveProfiles("p2")
class TestConstructorInjectionTests @Autowired constructor(
    private val constPathController: ConstPathController,
) {

    @Test
    fun beanOfTheMainSourcesIsInjectedIntoTheTestConstructor() {
        assertEquals("pets", constPathController.pets())
    }
}
