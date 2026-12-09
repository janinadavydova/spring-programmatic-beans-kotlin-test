package com.mytests.spring.kotlinDSL

import com.mytests.spring.kotlinDSL.constpath.ConstPathController
import com.mytests.spring.kotlinDSL.transitive.BusinessFoo
import com.mytests.spring.kotlinDSL.transitive.CoreBar
import com.mytests.spring.kotlinDSL.transitive.CoreBeans
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationContext
import org.springframework.test.context.ActiveProfiles
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

// Runtime answers for the IDE CLI cases, found without `ide`.
@SpringBootTest
@ActiveProfiles("p2")
class CliCasesRuntimeTests {

    @Autowired private lateinit var context: ApplicationContext

    // S01: registry.registerBean("clazz1", Clazz1::class.java) in NewBeanRegistrar
    @Test
    fun clazz1IsRegisteredByNameAndClass() {
        assertEquals(Clazz1::class.java, context.getType("clazz1"))
        assertEquals(listOf("clazz1"), context.getBeanNamesForType(Clazz1::class.java).toList())
    }

    // S05-S08: BusinessFoo is registered only through register(registrar = businessBeans)
    @Test
    fun transitivelyRegisteredBeanIsInTheContext() {
        val names = context.getBeanNamesForType(BusinessFoo::class.java).toList()
        println("BusinessFoo bean names: $names")
        assertEquals(1, names.size)
        assertSame(context.getBean(BusinessFoo::class.java), context.getBean("coreBar", CoreBar::class.java).businessFoo)
        assertTrue(context.getBeanNamesForType(CoreBeans::class.java).isEmpty(), "a registrar is not a bean")
    }

    // S04: @GetMapping(BASE + "/pets") with const val BASE = "/api"
    @Test
    fun constantPathResolvesToTheFullRoute() {
        val mapping = context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping::class.java)
        val handler = mapping.handlerMethods.entries.single { "/api/pets" in it.key.patternValues }.value
        assertEquals(ConstPathController::class.java, handler.beanType)
        assertEquals("pets", handler.method.name)
    }
}
