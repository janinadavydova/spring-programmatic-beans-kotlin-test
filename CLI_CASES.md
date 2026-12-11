# IDE CLI cases (KSS-89)

These cases check what `ide` reports about the programmatic bean registrations of this project.
The expected answer of each case comes from the running context, in `CliCasesRuntimeTests`, `InspectionSamplesRuntimeTests`, `TestConstructorInjectionTests` and `SpringProgrammaticBeansKotlinTestApplicationTests`, not from `ide`.
The verification suite of the IDE CLI runs the same cases from `idecli/verification/cases` in the monorepo, on the fixture archive of `e0c83df`.

Run the expected answers:

```bash
./gradlew test
```

Prepare the CLI:

```bash
ide warmup --path .
```

## Cases

| Case | Issue | Command | Anchor | Expected (runtime) |
|---|---|---|---|---|
| S01 | IDEA-385861 | `ide spring beans --name clazz1` | `NewBeanRegistrar.kt:18` `registry.registerBean("clazz1", Clazz1::class.java)` | One bean `clazz1` of type `Clazz1` |
| S02 | IDEA-385861 | `ide spring beans --type com.mytests.spring.kotlinDSL.Clazz2` | `NewBeanRegistrar.kt:19` `registry.registerBean(Clazz2::class.java)` | One bean of type `Clazz2` |
| S03 | IDEA-385864 | `ide spring beans --type com.mytests.spring.kotlinDSL.Zxcv3` | `NewBeanRegistrar.kt:26` `registry.registerBean("zxcvPrim", Zxcv3::class.java) { ... }` | Two beans `zxcvPrim` and `zxcv3`, not `Zxcv3#n` |
| S04 | IDEA-390360 | `ide spring endpoint --route /api/pets` | `constpath/ConstPathController.kt:12` `@GetMapping(BASE + "/pets")` | `GET /api/pets` handled by `ConstPathController.pets()` |
| S05 | IDEA-385283 | `ide spring beans --type com.mytests.spring.kotlinDSL.transitive.BusinessFoo` | `transitive/CoreBeans.kt:7` `register(registrar = businessBeans)` | Same fixture as S06. The diagram of the issue is IDEA-only. |
| S06 | IDEA-385281 | `ide spring beans --type com.mytests.spring.kotlinDSL.transitive.BusinessFoo` | `transitive/BusinessBeans.kt:8` `registerBean<BusinessFoo>()` | One bean `com.mytests.spring.kotlinDSL.transitive.BusinessFoo#0` |
| S07 | IDEA-385281 | `ide spring bean --location src/main/kotlin/com/mytests/spring/kotlinDSL/transitive/CoreBeans.kt:12:BusinessFoo` | `transitive/CoreBeans.kt:12` `bean<BusinessFoo>()` | One candidate, `registerBean<BusinessFoo>()` in `BusinessBeans` |
| S08 | IDEA-385281 | `ide diagnostics --warnings --file src/main/kotlin/com/mytests/spring/kotlinDSL/transitive/BusinessBeans.kt` | `transitive/BusinessBeans.kt:8` | No "No matching autowired candidates found" |
| S09 | KAIVS-207 | `ide spring beans` | the project root, with a main and a test context | Each bean once, or once per context with the module on the line |
| S10 | IDEA-385282 | `ide spring bean --name com.mytests.spring.kotlinDSL.transitive.CoreFoo#0` | `transitive/CoreBeans.kt:12` `CoreBar(coreFoo = bean<CoreFoo>(), ...)` | Injected into `coreBar` at `CoreBeans.kt:12` |
| S11 | IDEA-390493 | `ide spring bean --location src/test/kotlin/com/mytests/spring/kotlinDSL/TestConstructorInjectionTests.kt:14:constPathController` | `src/test/kotlin/com/mytests/spring/kotlinDSL/TestConstructorInjectionTests.kt:14` `private val constPathController: ConstPathController` | One candidate `constPathController` at `ConstPathController.kt:11` |
| S12 | IDEA-390493 | `ide diagnostics --warnings --file src/test/kotlin/com/mytests/spring/kotlinDSL/TestConstructorInjectionTests.kt` | the same parameter as S11 | No autowiring warning |
| S13 | IDEA-176032 | `ide spring beans --type com.mytests.spring.misplacedscan.MisplacedBeanA` | `src/main/kotlin/misplaced/MisplacedScan.kt:13` `@Component class MisplacedBeanA`; control `src/main/kotlin/com/mytests/spring/placedscan/PlacedScan.kt:13` | One bean `misplacedBeanA`, as the control lists `placedBeanA` |
| S14 | IDEA-176032 | `ide spring bean --location src/main/kotlin/misplaced/MisplacedScan.kt:16:misplacedBeanA` | `src/main/kotlin/misplaced/MisplacedScan.kt:16` `class MisplacedBeanB(val misplacedBeanA: MisplacedBeanA)` | One candidate at `MisplacedScan.kt:13` |
| S15 | IDEA-381826 | `ide spring bean --location src/main/kotlin/com/mytests/spring/kotlinDSL/Foo.kt:4:Foo1` | `Foo.kt:4` `class Foo1` | The bean `foo1`, registered at `MyBeanRegistrar.kt:13` |
| S16 | IDEA-386556 | `ide spring bean --location src/main/kotlin/com/mytests/spring/kotlinDSL/AutowireAllFieldController.kt:52:zxcv5_List` | `AutowireAllFieldController.kt:52` `lateinit var zxcv5_List: List<Zxcv5>` | One candidate `zxcv5List` at `NewBeanRegistrar.kt:42`, on one line |
| S17 | IDEA-359137 | `ide move-file --file src/main/kotlin/com/mytests/spring/kotlinDSL/constpath/ConstPathController.kt --to src/main/kotlin/com/mytests/outside`, then `ide diagnostics --warnings --file src/test/kotlin/com/mytests/spring/kotlinDSL/TestConstructorInjectionTests.kt` | the same parameter as S11 | After the move, "Could not autowire" on line 14. No scan covers `com.mytests.outside`. |
| S18 | IDEA-385168 | `ide diagnostics --warnings --file src/main/kotlin/com/mytests/spring/kotlinDSL/scheduling/SuspendScheduledJobs.kt` | `scheduling/SuspendScheduledJobs.kt:16` `@Scheduled suspend fun refresh()`; control `scheduling/ScheduledArgumentControl.kt:13` `@Scheduled fun refresh(reason: String)` | No "@Scheduled methods must not take any arguments" on the suspend function; the control reports it. The context starts with the suspend job. |
| S19 | IDEA-376674 | `ide spring bean --location src/test/kotlin/com/mytests/spring/kotlinDSL/SpringProgrammaticBeansKotlinTestApplicationTests.kt:19:foo1` | test `SpringProgrammaticBeansKotlinTestApplicationTests.kt:19` `@Autowired private lateinit var foo1: Foo1` | The property is an injection point; the test context fills it |
| S20 | Found beside IDEA-376674 | `ide diagnostics --warnings --file src/test/kotlin/com/mytests/spring/kotlinDSL/SpringProgrammaticBeansKotlinTestApplicationTests.kt` | the `@Autowired` fields of the same test class | No "Could not autowire": the test passes, so every field is injected |
| S21 | IDEA-363471 | `ide diagnostics --warnings --file src/main/kotlin/com/mytests/spring/kotlinDSL/autowiredctor/AutowiredCtorService.kt` | `autowiredctor/AutowiredCtorService.kt:9` `@Service class AutowiredCtorService @Autowired constructor(...)` | A hint that `@Autowired` on the only constructor is redundant; the bean gets its dependency at runtime. S12 is the test constructor that needs it |
| S25 | IDEA-382831 | `ide diagnostics --warnings --file src/main/kotlin/com/mytests/spring/kotlinDSL/inspections/ScheduledSchedulerSamples.kt` | `inspections/ScheduledSchedulerSamples.kt:22` `@Scheduled(..., scheduler = "nonExistentScheduler")`; control line 30 `scheduler = "sampleTaskScheduler"` | "Cannot resolve bean 'nonExistentScheduler'"; nothing on the control. With its profile, the context fails. |
| S26 | IDEA-388931 | `ide diagnostics --warnings --file src/main/kotlin/com/mytests/spring/kotlinDSL/inspections/CacheResolverSamples.kt` | `inspections/CacheResolverSamples.kt:24` `cacheResolver = "sampleCacheManager"`; control line 28 `cacheResolver = "sampleCacheResolver"` | "Bean must be of 'org.springframework.cache.interceptor.CacheResolver' type"; nothing on the control |
| S27 | IDEA-388935 | `ide diagnostics --warnings --file src/main/kotlin/com/mytests/spring/kotlinDSL/inspections/CacheablePrivateSamples.kt` | `inspections/CacheablePrivateSamples.kt:11` `@Cacheable` on `private fun hidden()`; control line 15, a public function | "Caching annotations should be defined on public methods"; nothing on the control |
| S28 | IDEA-388938 | `ide diagnostics --warnings --file src/main/kotlin/com/mytests/spring/kotlinDSL/inspections/DependsOnSamples.kt` | `inspections/DependsOnSamples.kt:11` `@DependsOn("nonExistentBean")`; control line 16 `@DependsOn("constPathController")` | "Cannot resolve bean 'nonExistentBean'"; nothing on the control. With its profile, the context fails. |
| S29 | IDEA-389045 | `ide diagnostics --warnings --file src/main/kotlin/com/mytests/spring/kotlinDSL/inspections/LookupSamples.kt` | `inspections/LookupSamples.kt:11` `@Lookup("constPathController") abstract fun wrongType(): PlacedBeanA`; control line 15 returns `ConstPathController` | "Bean must be of 'com.mytests.spring.placedscan.PlacedBeanA' type"; nothing on the control. `wrongType()` throws a `ClassCastException`. |
| Control | IDEA-379047 | `ide spring beans --name foo1` | `MyBeanRegistrar.kt:13` `registerBean<Foo1>(name = "foo1")` | One bean `foo1`. IDEA marks this form "ok". |

An anchor that starts with `src/` is relative to the project root.
The other anchors are relative to `src/main/kotlin/com/mytests/spring/kotlinDSL/`.

## Last run

2026-12-11, `ide 1.4.29-nightly`, backend `ILS-271.5019.0`, macOS, JDK 25, Kotlin 2.5.0, Spring Boot 4.2.0, sources of `e0c83df`:

| Case | Result | Bug | CLI answer |
|---|---|---|---|
| S01 | Fail | KAIVS-206 | `No beans match` |
| S02 | Fail | KAIVS-206 | `No beans match` |
| S03 | Fail | KAIVS-206 | `No beans match` |
| S04 | Pass | | `GET /api/pets`, handler `ConstPathController.pets()` at `ConstPathController.kt:13`, response `String (body)` |
| S05 | Fail | KAIVS-206 | `No beans match` |
| S06 | Fail | KAIVS-206 | `No beans match` |
| S07 | Refused | KAIVS-206, KAIVS-211 | "The position is outside a class". A `bean<T>()` call in the DSL lambda cannot be addressed by location. |
| S08 | Not meaningful | | `no diagnostics found` on 2026-12-10, not run again. The model has no registrar beans at all, so this result cannot show the bug. |
| S09 | Fail | KAIVS-207 | The header says 36 beans and prints the same 18 lines twice, one block per context, with no module on a line. |
| S10 | Fail | KAIVS-206 | `No bean named com.mytests.spring.kotlinDSL.transitive.CoreFoo#0` |
| S11 | Pass | | `Candidates: 1`, `constPathController` at `ConstPathController.kt:11` |
| S12 | Pass | | `No diagnostics found.` |
| S13 | Fail | IDEA-176032 | `No beans match`. The control lists `placedBeanA`. |
| S14 | Fail | IDEA-176032 | `Candidates: none in the model`. The control finds `placedBeanA`. |
| S15 | Refused | KAIVS-211 | "The position is outside a class" |
| S16 | Refused | KAIVS-211 | "The position is outside a class" |
| S17 | Pass | | Run on 2026-12-11 with `ide 1.4.29-nightly` on a copy of `c7da345`: after the move, `TestConstructorInjectionTests.kt:14:16: warning: Could not autowire.` |
| S18 | Pass | | `No diagnostics found.` on the suspend function; the control gives `ScheduledArgumentControl.kt:13:8: warning: @Scheduled methods must not take any arguments` |
| S19 | Refused | KAIVS-211 | "The position is outside a class" |
| S20 | Fail | KAIVS-206 | 23 warnings `Could not autowire. No beans of ... type found`, one for each `@Autowired` field; lines 48-50 are also IDEA-385860 |
| S21 | Fail | IDEA-363471 | `No diagnostics found.` IntelliJ IDEA has no such inspection yet; the parameter resolves to `constPathController` |
| S25 | Pass | | `ScheduledSchedulerSamples.kt:22:48: warning: Cannot resolve bean 'nonExistentScheduler'`; nothing on the control. IDEA-382831 is In Progress, but this inheritor already works on Kotlin. |
| S26 | Pass | | `CacheResolverSamples.kt:24:52: warning: Bean must be of 'org.springframework.cache.interceptor.CacheResolver' type`; nothing on the control |
| S27 | Pass | | `CacheablePrivateSamples.kt:11:4: warning: Caching annotations should be defined on public methods`, and `12:16: warning: Methods annotated with '@Cacheable' must be overridable`; nothing on the control |
| S28 | Pass | | `DependsOnSamples.kt:11:11: warning: Cannot resolve bean 'nonExistentBean'`; nothing on the control |
| S29 | Pass | | `LookupSamples.kt:11:12: warning: Bean must be of 'com.mytests.spring.placedscan.PlacedBeanA' type`; nothing on the control |
| Control | Fail | KAIVS-206 | `No beans match` |

**Common cause:** the Spring model of the CLI holds no bean that a `BeanRegistrar` or a `BeanRegistrarDsl` registers (KAIVS-206).
It lists the registrars themselves as `component` beans instead: `myBeanRegistrar`, `newBeanRegistrar` and `coreBeans`.
At runtime a registrar is not a bean; `CliCasesRuntimeTests` checks this for `CoreBeans`.
