package beverc.plugin.dsl

import beverc.fir.ShapeParameter
import beverc.model.FunctionShape
import beverc.model.FunctionTemplate
import beverc.plugin.BevercShapeKey
import beverc.plugin.dsl.context.BodyContext
import beverc.plugin.dsl.context.SiblingContext
import beverc.plugin.dsl.rule.FunctionRule
import beverc.plugin.dsl.spec.BodyReplacementSpec
import beverc.plugin.dsl.spec.SiblingSpec
import beverc.plugin.selection.FunctionSelector
import org.jetbrains.kotlin.GeneratedDeclarationKey
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.name.Name

@BevercDsl
public class FunctionsBuilder internal constructor(private val selector: FunctionSelector) {
  private val replacements = mutableListOf<BodyReplacementSpec>()
  private val siblings = mutableListOf<SiblingSpec>()

  /** Replaces the bodies of the matching functions with [template]. */
  public fun replaceBody(template: FunctionTemplate) {
    replaceBody { template }
  }

  /** Chooses a template per function. Return `null` to let the next matching rule try. */
  public fun replaceBody(template: BodyContext.() -> FunctionTemplate?) {
    replacements += BodyReplacementSpec(template)
  }

  /**
   * Generates a function from the top-level `@Shape` function [shape] (`shape(::overload)`) next to each matching
   * member function. By default [name] creates an overload of the original. [parameters] replaces
   * `vararg ...: ParameterSplice` in the signature, and [returnType] is required when the shape function returns
   * `ReturnTypeSplice` (e.g. `{ original.resolvedReturnType }`). [body] supplies the implementation in IR and can
   * be omitted for an `external` function.
   *
   * [BodyContext.generatedSibling] and [BodyContext.generatedFrom] link the two functions across overloads.
   */
  public fun sibling(
    shape: FunctionShape,
    key: GeneratedDeclarationKey = BevercShapeKey,
    returnType: (SiblingContext.() -> ConeKotlinType)? = null,
    parameters: SiblingContext.() -> List<ShapeParameter> = { emptyList() },
    name: SiblingContext.() -> Name = { original.name },
    body: (BodyContext.() -> FunctionTemplate?)? = null,
  ) {
    if (shape.function.isReturnTypeSplice) {
      requireNotNull(returnType) { "Shape function '${shape.name}' returns `ReturnTypeSplice`: pass `returnType`" }
    } else {
      require(returnType == null) { "Shape function '${shape.name}' does not return `ReturnTypeSplice`: drop `returnType`" }
    }
    siblings += SiblingSpec(
      shape = shape,
      key = key,
      returnType = returnType,
      parameters = parameters,
      name = name,
      body = body?.let(::BodyReplacementSpec)
    )
  }

  internal fun build(): FunctionRule {
    return FunctionRule(selector, replacements.toList(), siblings.toList())
  }
}
