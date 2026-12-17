package beverc.plugin.dsl.spec

import beverc.fir.ShapeParameter
import beverc.model.FunctionShape
import beverc.plugin.dsl.context.SiblingContext
import org.jetbrains.kotlin.GeneratedDeclarationKey
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.name.Name

/** A member generated next to every selected function, from the shape function [shape]. */
internal class SiblingSpec(
  val shape: FunctionShape,
  val key: GeneratedDeclarationKey,
  val typeArguments: SiblingContext.() -> List<ConeKotlinType>,
  val parameters: SiblingContext.() -> List<ShapeParameter>,
  val name: SiblingContext.() -> Name,
  val body: BodyReplacementSpec?,
)
