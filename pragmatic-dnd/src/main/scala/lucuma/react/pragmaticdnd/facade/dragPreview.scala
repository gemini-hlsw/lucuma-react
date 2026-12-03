// Copyright (c) 2016-2026 Association of Universities for Research in Astronomy, Inc. (AURA)
// For license information see LICENSE or https://opensource.org/licenses/BSD-3-Clause

package lucuma.react.pragmaticdnd.facade

import org.scalajs.dom.HTMLElement

import scalajs.js
import scalajs.js.annotation.JSImport

@js.native
trait Position extends js.Object:
  var x: Double
  var y: Double

object Position:
  def apply(x: Double, y: Double): Position =
    val p = (new js.Object).asInstanceOf[Position]
    p.x = x
    p.y = y
    p

@js.native
trait GetOffsetArgs extends js.Object:
  var container: HTMLElement

@js.native
trait RenderArgs extends js.Object:
  var container: HTMLElement

type GetOffsetFn = js.Function1[GetOffsetArgs, Position]

type RenderFn = js.Function1[RenderArgs, js.Function0[Unit]]

@js.native
trait SetCustomNativeDragPreviewArgs extends js.Object:
  var render: RenderFn
  var nativeSetDragImage: NativeSetDragImage
  var getOffset: js.UndefOr[GetOffsetFn]

object SetCustomNativeDragPreviewArgs:
  def apply(
    render:             RenderFn,
    nativeSetDragImage: NativeSetDragImage,
    getOffset:          js.UndefOr[GetOffsetFn] = js.undefined
  ): SetCustomNativeDragPreviewArgs =
    val p = (new js.Object).asInstanceOf[SetCustomNativeDragPreviewArgs]
    p.render = render
    p.nativeSetDragImage = nativeSetDragImage
    p.applyOrNot(getOffset, _.getOffset = _)
    p

@js.native
trait PointerOutsideOfPreviewArgs extends js.Object:
  var x: String
  var y: String

object PointerOutsideOfPreviewArgs:
  def apply(x: String, y: String): PointerOutsideOfPreviewArgs =
    val p = (new js.Object).asInstanceOf[PointerOutsideOfPreviewArgs]
    p.x = x
    p.y = y
    p

@js.native
trait PreserveOffsetOnSourceArgs extends js.Object:
  var element: HTMLElement
  var input: Input

object PreserveOffsetOnSourceArgs:
  def apply(element: HTMLElement, input: Input): PreserveOffsetOnSourceArgs =
    val p = (new js.Object).asInstanceOf[PreserveOffsetOnSourceArgs]
    p.element = element
    p.input = input
    p

@js.native
trait DisableNativeDragPreviewArgs extends js.Object:
  var nativeSetDragImage: NativeSetDragImage

object DisableNativeDragPreviewArgs:
  def apply(nativeSetDragImage: NativeSetDragImage): DisableNativeDragPreviewArgs =
    val p = (new js.Object).asInstanceOf[DisableNativeDragPreviewArgs]
    p.nativeSetDragImage = nativeSetDragImage
    p

@js.native
@JSImport(
  "@atlaskit/pragmatic-drag-and-drop/utils/set-custom-native-drag-preview",
  JSImport.Namespace
)
object SetCustomNativeDragPreviewRaw extends js.Object:
  def setCustomNativeDragPreview(args: SetCustomNativeDragPreviewArgs): Unit = js.native

@js.native
@JSImport(
  "@atlaskit/pragmatic-drag-and-drop/utils/pointer-outside-of-preview",
  JSImport.Namespace
)
object PointerOutsideOfPreviewRaw extends js.Object:
  def pointerOutsideOfPreview(point: PointerOutsideOfPreviewArgs): GetOffsetFn = js.native

@js.native
@JSImport(
  "@atlaskit/pragmatic-drag-and-drop/utils/disable-native-drag-preview",
  JSImport.Namespace
)
object DisableNativeDragPreviewRaw extends js.Object:
  def disableNativeDragPreview(args: DisableNativeDragPreviewArgs): Unit = js.native

@js.native
@JSImport("@atlaskit/pragmatic-drag-and-drop/utils/center-under-pointer", JSImport.Namespace)
object CenterUnderPointerRaw extends js.Object:
  val centerUnderPointer: GetOffsetFn = js.native

@js.native
@JSImport("@atlaskit/pragmatic-drag-and-drop/utils/preserve-offset-on-source", JSImport.Namespace)
object PreserveOffsetOnSourceRaw extends js.Object:
  def preserveOffsetOnSource(args: PreserveOffsetOnSourceArgs): GetOffsetFn = js.native
