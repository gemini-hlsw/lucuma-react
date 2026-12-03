// Copyright (c) 2016-2026 Association of Universities for Research in Astronomy, Inc. (AURA)
// For license information see LICENSE or https://opensource.org/licenses/BSD-3-Clause

package lucuma.react.pragmaticdnd.facade

import org.scalajs.dom.Element

import scalajs.js
import scalajs.js.annotation.JSName

/**
 * The native `DataTransfer.setDragImage`: image element, x offset and y offset.
 */
type NativeSetDragImage = js.Function3[Element, Double, Double, Unit]

/**
 * The common data that is provided to all events.
 *
 * @typeparam
 *   {S} Source (Draggable)
 * @typeparam
 *   {T} Target (Drop Target)
 */
@js.native
trait BaseEventPayload[S, T] extends js.Object {

  /**
   * Location history for the drag operation
   */
  var location: DragLocationHistory[T]

  /**
   * Data associated with the entity that is being dragged
   */
  var source: ElementDragPayload[S]
}

object BaseEventPayload:
  def apply[S, T](
    location: DragLocationHistory[T],
    source:   ElementDragPayload[S]
  ): BaseEventPayload[S, T] =
    val p = (new js.Object).asInstanceOf[BaseEventPayload[S, T]]
    p.location = location
    p.source = source
    p

/**
 * The payload of `onGenerateDragPreview`, the only event carrying `nativeSetDragImage`.
 */
@js.native
trait GenerateDragPreviewPayload[S, T] extends BaseEventPayload[S, T] {

  /**
   * The native `setDragImage`, `null` when the browser does not provide it. See the
   * `nativeSetDragImage` extension for an `Option`.
   */
  @JSName("nativeSetDragImage")
  var nativeSetDragImageRaw: NativeSetDragImage | Null
}
