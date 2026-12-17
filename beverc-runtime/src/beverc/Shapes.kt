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
 * - `external` functions are generated `external`.
 *
 * A top-level function can be a shape on its own, captured into a [FunctionShape]: the signature of a single
 * generated function, e.g. the sibling of each selected function (`FunctionsBuilder.sibling`). Get it with a
 * reference, `shape(::overload)`, so the plugin is linked to the declaration rather than to its name:
 *
 * ```
 * @Shape
 * private external fun <R> overload(pointer: Long, vararg parameters: ParameterSplice): R
 * ```
 *
 * The rules of member shapes apply to it, and its own type parameters stand for the types chosen by the plugin.
 * Its body is ignored (write `external`, or e.g. `= TODO()`). The generated function is final.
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
 * @Shape private external fun <R> overload(pointer: Long, vararg parameters: ParameterSplice): R
 *
 * createFunctionFromShape(owner, shape(::overload).bind(returnType), Key, name = original.name,
 *   parameters = original.valueParameterSymbols.map { ShapeParameter(it.name, typeFor(it)) })
 * ```
 */
public sealed interface ParameterSplice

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
 *
 * Kotlin has no syntax for the type arguments of a callable reference, so it must infer them: a type parameter
 * of the shape function can be its whole return type (`: R` or `: R?`), inferred from this parameter's type, but
 * cannot appear in a parameter or inside another type. Use `vararg ...: ParameterSplice` for parameters whose
 * types the plugin computes.
 */
@Suppress("UNUSED_PARAMETER")
public fun shape(shapeFunction: KFunction<Any?>): FunctionShape =
  throw IllegalStateException(
    "beverc.shape() is a compiler intrinsic. Apply the beverc compiler plugin to the module declaring shapes."
  )
