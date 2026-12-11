# IDE CLI cases (KSS-89)

These cases check what `ide` reports about the programmatic bean registrations of this project.
The expected answer of each case comes from the running context, in `CliCasesRuntimeTests` and `SpringProgrammaticBeansKotlinTestApplicationTests`, not from `ide`.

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
| S03 | IDEA-385864 | `ide spring beans --name zxcvPrim` | `NewBeanRegistrar.kt:26` `registry.registerBean("zxcvPrim", Zxcv3::class.java) { ... }` | One bean `zxcvPrim`, not `Zxcv3#n` |
| S04 | IDEA-390360 | `ide spring endpoint --route /api/pets` | `constpath/ConstPathController.kt:12` `@GetMapping(BASE + "/pets")` | `GET /api/pets` handled by `ConstPathController.pets()` |
| S05 | IDEA-385283 | `ide spring beans --type com.mytests.spring.kotlinDSL.transitive.BusinessFoo` | `transitive/CoreBeans.kt:7` `register(registrar = businessBeans)` | Same fixture as S06. The diagram of the issue is IDEA-only. |
| S06 | IDEA-385281 | `ide spring beans --type com.mytests.spring.kotlinDSL.transitive.BusinessFoo` | `transitive/BusinessBeans.kt:8` `registerBean<BusinessFoo>()` | One bean `com.mytests.spring.kotlinDSL.transitive.BusinessFoo#0` |
| S07 | IDEA-385281 | `ide spring bean --location src/main/kotlin/com/mytests/spring/kotlinDSL/transitive/CoreBeans.kt:12:BusinessFoo` | `transitive/CoreBeans.kt:12` `bean<BusinessFoo>()` | One candidate, `registerBean<BusinessFoo>()` in `BusinessBeans` |
| S08 | IDEA-385281 | `ide diagnostics --warnings --file src/main/kotlin/com/mytests/spring/kotlinDSL/transitive/BusinessBeans.kt` | `transitive/BusinessBeans.kt:8` | No "No matching autowired candidates found" |
| S18 | IDEA-385168 | `ide diagnostics --warnings --file src/main/kotlin/com/mytests/spring/kotlinDSL/scheduling/SuspendScheduledJobs.kt` | `scheduling/SuspendScheduledJobs.kt:16` `@Scheduled suspend fun refresh()`; control `scheduling/ScheduledArgumentControl.kt:12` `@Scheduled fun refresh(reason: String)` | No "@Scheduled methods must not take any arguments" on the suspend function; the control reports it. The context starts with the suspend job. |
| Control | IDEA-379047 | `ide spring beans --name foo1` | `MyBeanRegistrar.kt:13` `registerBean<Foo1>(name = "foo1")` | One bean `foo1`. IDEA marks this form "ok". |

The paths in the anchors are relative to `src/main/kotlin/com/mytests/spring/kotlinDSL/`.

## Last run

2026-12-10, `ide 1.0.11-nightly.321`, backend `ILS-271.4826.0`, macOS, JDK 25, Kotlin 2.5.0, Spring Boot 4.2.0:

| Case | Result | CLI answer |
|---|---|---|
| S01 | Fail | `No beans match` |
| S02 | Fail | `No beans match` |
| S03 | Fail | `No beans match` |
| S04 | Pass | `GET /api/pets`, handler `ConstPathController.pets()` at `ConstPathController.kt:13`, response `String (body)` |
| S05 | Fail | `No beans match` |
| S06 | Fail | `No beans match` |
| S07 | Refused | "The position is outside a class". A `bean<T>()` call in the DSL lambda cannot be addressed by location. |
| S08 | Not meaningful | `no diagnostics found`. The model has no registrar beans at all, so this result cannot show the bug. |
| Control | Fail | `No beans match` |

**Common cause:** the Spring model of the CLI holds no bean that a `BeanRegistrar` or a `BeanRegistrarDsl` registers.
It lists the registrars themselves as `component` beans instead: `myBeanRegistrar`, `newBeanRegistrar` and `coreBeans`.
At runtime a registrar is not a bean; `CliCasesRuntimeTests` checks this for `CoreBeans`.
