package com.mytests.spring.kotlinDSL

import com.mytests.spring.kotlinDSL.autowiredctor.AutowiredCtorService
import com.mytests.spring.kotlinDSL.constpath.ConstPathController
import com.mytests.spring.kotlinDSL.scheduling.SuspendScheduledJobs
import com.mytests.spring.kotlinDSL.transitive.BusinessFoo
import com.mytests.spring.kotlinDSL.transitive.CoreBar
import com.mytests.spring.kotlinDSL.transitive.CoreBeans
import com.mytests.spring.kotlinDSL.transitive.CoreFoo
import com.mytests.spring.misplacedscan.MisplacedBeanA
import com.mytests.spring.misplacedscan.MisplacedBeanB
import com.mytests.spring.placedscan.PlacedBeanA
import com.mytests.spring.placedscan.PlacedBeanB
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

    // IDEA-385282: CoreFoo is registered by registerBean<CoreFoo>() and injected into coreBar by bean<CoreFoo>()
    @Test
    fun coreFooIsInjectedIntoCoreBar() {
        val names = context.getBeanNamesForType(CoreFoo::class.java).toList()
        println("CoreFoo bean names: $names")
        assertEquals(listOf("com.mytests.spring.kotlinDSL.transitive.CoreFoo#0"), names)
        assertSame(context.getBean(CoreFoo::class.java), context.getBean("coreBar", CoreBar::class.java).coreFoo)
    }

    // IDEA-381826: registerBean<Foo1>(name = "foo1") in MyBeanRegistrar
    @Test
    fun foo1IsRegisteredByTheDsl() {
        assertEquals(listOf("foo1"), context.getBeanNamesForType(Foo1::class.java).toList())
    }

    // IDEA-386556: with custom.config.p1=aaa, NewBeanRegistrar registers zxcv5List, not zxcv5List2
    @Test
    fun conditionalListBeanIsZxcv5List() {
        assertTrue(context.containsBean("zxcv5List"))
        assertTrue(!context.containsBean("zxcv5List2"))
    }

    // IDEA-176032: @ComponentScan in a Kotlin file outside the folder of its package, and the control
    @Test
    fun misplacedAndPlacedScansFindTheirComponents() {
        assertEquals(listOf("misplacedBeanA"), context.getBeanNamesForType(MisplacedBeanA::class.java).toList())
        assertEquals(listOf("misplacedBeanB"), context.getBeanNamesForType(MisplacedBeanB::class.java).toList())
        assertEquals(listOf("placedBeanA"), context.getBeanNamesForType(PlacedBeanA::class.java).toList())
        assertEquals(listOf("placedBeanB"), context.getBeanNamesForType(PlacedBeanB::class.java).toList())
    }

    // S04: @GetMapping(BASE + "/pets") with const val BASE = "/api"
    @Test
    fun constantPathResolvesToTheFullRoute() {
        val mapping = context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping::class.java)
        val handler = mapping.handlerMethods.entries.single { "/api/pets" in it.key.patternValues }.value
        assertEquals(ConstPathController::class.java, handler.beanType)
        assertEquals("pets", handler.method.name)
    }

    // S18, IDEA-385168: the context starts with a suspending @Scheduled function; the control with an argument stays out under its profile
    @Test
    fun suspendScheduledFunctionIsAcceptedAndTheControlIsInactive() {
        assertEquals(listOf("suspendScheduledJobs"), context.getBeanNamesForType(SuspendScheduledJobs::class.java).toList())
        assertTrue(!context.containsBean("scheduledArgumentControl"))
    }

    // S21, IDEA-363471: a Kotlin bean with @Autowired on its only constructor gets its dependency
    @Test
    fun autowiredConstructorServiceIsInTheContext() {
        assertEquals(listOf("autowiredCtorService"), context.getBeanNamesForType(AutowiredCtorService::class.java).toList())
    }
}
