package beverc

import beverc.model.ClassShape
import beverc.model.FunctionShape
import kotlin.reflect.KClass
import kotlin.reflect.KFunction

/**
 * Marks a class or interface as a **shape**: the plain-Kotlin description of declarations a plugin generates
 * in FIR (a class, its supertypes, constructors and member signatures). The beverc compiler plugin captures it
 * into a [ClassShape]; get it with [shape] and generate from it with the `beverc.fir` functions
 * (`createNestedClassFromShape`, `createPropertiesFromShape`, ...).
 *
 * ```
 * @Shape
 * private abstract class CodecShape<R> : CodecMirror<R> {   // R is bound per generated class
 *   abstract override val recordClass: Class<R>
 *   abstract override fun decode(reader: ReaderMirror): R
 * }
 * ```
 *
 * - Type parameters of the shape stand for types chosen by the plugin when the shape is bound; types of the
 *   target compilation are written with [Mirror]s, and [This] is the generated class.
 * - Member bodies are ignored: FIR declares the members, the IR phase (templates) fills their bodies. In a
 *   class shape, `abstract` members are therefore generated as final members; in an interface shape they stay
 *   abstract. The shape's class itself may be `abstract` (it is generated final) or `open` (generated open).
 * - The visibility of the shape and of its members is the visibility of the generated declarations.
 * - Members with their own type parameters are not supported.
 * - A `vararg` parameter of type [ParameterSplice] stands for parameters the plugin computes per generated
 *   declaration (e.g. derived from a user's function); see `beverc.fir.ShapeParameter`.
 * - A return type of [ReturnTypeSplice] stands for the return type the plugin computes per generated function.
 * - `external` functions are generated `external`.
 *
 * A top-level function can be a shape on its own, captured into a [FunctionShape]: the signature of a single
 * generated function, e.g. the sibling of each selected function (`FunctionsBuilder.sibling`). Get it with a
 * reference, `shape(::overload)`, so the plugin is linked to the declaration rather than to its name:
 *
 * ```
 * @Shape
 * private external fun overload(pointer: Long, vararg parameters: ParameterSplice): ReturnTypeSplice
 *
 * @Shape
 * fun prefixed(prefix: String, vararg parameters: ParameterSplice): ReturnTypeSplice = shapeBody()
 * ```
 *
 * The rules of member shapes apply to it; it cannot have type parameters (use the splices for the types the
 * plugin computes). Its body is never used: write `external` or `= shapeBody()`. The generated function is final.
 */
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.BINARY)
@MustBeDocumented
public annotation class Shape

/**
 * In a `@Shape` function or constructor, `vararg name: ParameterSplice` marks where the parameters the plugin
 * passes when generating it are inserted:
 *
 * ```
 * @Shape private external fun overload(pointer: Long, vararg parameters: ParameterSplice): ReturnTypeSplice
 *
 * createFunctionFromShape(owner, shape(::overload), Key, name = original.name,
 *   parameters = original.valueParameterSymbols.map { ShapeParameter(it.name, typeFor(it)) },
 *   returnType = original.resolvedReturnType)
 * ```
 */
public sealed interface ParameterSplice

/**
 * As the return type of a `@Shape` function, `ReturnTypeSplice` stands for the return type the plugin passes when
 * generating it (`returnType` of `createFunctionFromShape` and `FunctionsBuilder.sibling`), e.g. the return type of
 * the user's function the generated one is derived from. See [ParameterSplice] for an example.
 */
public sealed interface ReturnTypeSplice

/**
 * The body of a `@Shape` function that is not `external`: a shape only describes a signature, so its body is never
 * read, generated or called. `@Shape fun prefixed(prefix: String): ReturnTypeSplice = shapeBody()`
 */
public fun shapeBody(): Nothing =
  throw IllegalStateException("beverc.shapeBody(): the body of a @Shape function is not meant to be called.")

/**
 * Compiler intrinsic: returns the [ClassShape] of the `@Shape` class [shapeClass] of the same module
 * (`shape(CodecShape::class)`). Calls are replaced by the beverc compiler plugin.
 */
@Suppress("UNUSED_PARAMETER")
public fun shape(shapeClass: KClass<*>): ClassShape =
  throw IllegalStateException(
    "beverc.shape() is a compiler intrinsic. Apply the beverc compiler plugin to the module declaring shapes."
  )

/**
 * Compiler intrinsic: returns the [FunctionShape] of the top-level `@Shape` function [shapeFunction] of the same
 * module (`shape(::overload)`). Calls are replaced by the beverc compiler plugin.
 */
@Suppress("UNUSED_PARAMETER")
public fun shape(shapeFunction: KFunction<*>): FunctionShape =
  throw IllegalStateException(
    "beverc.shape() is a compiler intrinsic. Apply the beverc compiler plugin to the module declaring shapes."
  )
