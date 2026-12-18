// RUN_PIPELINE_TILL: FIR2IR
import beverc.*

class NotAShape

val notShape = <!NOT_A_SHAPE_REFERENCE!>shape(NotAShape::class)<!>

class PluginModuleType

@Shape
abstract class UsesPluginType {
  <!UNSUPPORTED_IN_TEMPLATE!>abstract val value: PluginModuleType<!>
}

@Shape
abstract class GenericMember {
  <!UNSUPPORTED_IN_TEMPLATE!>abstract fun <T> generic(value: T): T<!>
}

@Shape
abstract class WithDefault {
  abstract fun withDefault(<!UNSUPPORTED_IN_TEMPLATE!>x: Int = 1<!>): Int
}

@Shape
abstract class Nested {
  <!UNSUPPORTED_IN_TEMPLATE!>class Inner<!>
}

fun notAShapeFunction(): Int = 0

val notShapeFunction = <!NOT_A_SHAPE_REFERENCE!>shape(::notAShapeFunction)<!>

class HoldsShapeFunction {
  <!UNSUPPORTED_IN_TEMPLATE!>@Shape
  fun member(): Int = 0<!>
}

@Shape
fun shapeFunctionWithDefault(<!UNSUPPORTED_IN_TEMPLATE!>x: Int = 1<!>): Int = x

<!UNSUPPORTED_IN_TEMPLATE!>@Shape
fun <T> genericShapeFunction(): List<T> = shapeBody()<!>

<!UNSUPPORTED_IN_TEMPLATE!>@Shape
fun nullableReturnSplice(): ReturnTypeSplice? = null<!>

@Shape
fun returnSpliceAsParameter(<!UNSUPPORTED_IN_TEMPLATE!>value: ReturnTypeSplice<!>): Int = 0

// Only calls of the intrinsic are rewritten: a reference to it would throw when invoked.
val shapeReference: (kotlin.reflect.KClass<*>) -> beverc.model.ClassShape = <!INTRINSIC_REFERENCE!>::shape<!>
