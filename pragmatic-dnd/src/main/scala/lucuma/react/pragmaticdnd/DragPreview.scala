// Copyright (c) 2016-2026 Association of Universities for Research in Astronomy, Inc. (AURA)
// For license information see LICENSE or https://opensource.org/licenses/BSD-3-Clause

package lucuma.react.pragmaticdnd

import cats.syntax.all.*
import japgolly.scalajs.react.*
import japgolly.scalajs.react.hooks.HookResult
import japgolly.scalajs.react.vdom.ReactPortal
import japgolly.scalajs.react.vdom.html_<^.*
import lucuma.react.pragmaticdnd.facade.*
import org.scalajs.dom.HTMLElement

import scalajs.js

/**
 * State of a custom React drag preview, see `useDragPreview`.
 *
 * @param onGenerateDragPreview
 *   Pass it to a draggable, or to `useDragAndDropScope`/`useDragAndDropContext`.
 * @param source
 *   Data of the element being previewed, if any.
 */
final case class DragPreview[S, T](
  onGenerateDragPreview:           GenerateDragPreviewPayload[S, T] => Callback,
  source:                          Option[Data[S]],
  private[pragmaticdnd] container: Option[HTMLElement]
):
  /**
   * Renders `f` into the preview container while a preview is being generated, nothing otherwise.
   */
  def render(f: S => VdomNode): VdomNode =
    (container, source).mapN((c, d) => ReactPortal(f(d.value), c)).getOrElse(EmptyVdom)

object DragPreview:
  /** Where the native drag preview is placed relative to the pointer. */
  enum Offset:
    /** Pointer in the center of the preview. */
    case CenterUnderPointer

    /** Preview in front of the pointer, `x` and `y` are CSS values such as `"16px"`. */
    case PointerOutsideOfPreview(x: String, y: String)

    /** Preview placed as the dragged element was relative to the pointer. */
    case PreserveOffsetOnSource

    /** Offset in pixels computed from the preview container. */
    case Custom(f: HTMLElement => (Double, Double))

  private def toRaw[S, T](payload: GenerateDragPreviewPayload[S, T])(offset: Offset): GetOffsetFn =
    offset match
      case Offset.CenterUnderPointer            => CenterUnderPointerRaw.centerUnderPointer
      case Offset.PointerOutsideOfPreview(x, y) =>
        PointerOutsideOfPreviewRaw.pointerOutsideOfPreview(PointerOutsideOfPreviewArgs(x, y))
      case Offset.PreserveOffsetOnSource        =>
        PreserveOffsetOnSourceRaw.preserveOffsetOnSource:
          PreserveOffsetOnSourceArgs(payload.source.element, payload.location.current.input)
      case Offset.Custom(f)                     =>
        (args: GetOffsetArgs) =>
          val (x: Double, y: Double) = f(args.container)
          Position(x, y)

  /**
   * Mounts a custom native drag preview, call it from `onGenerateDragPreview`. `render` receives
   * the container and returns the cleanup.
   */
  def setCustomNativeDragPreview[S, T](
    payload: GenerateDragPreviewPayload[S, T],
    render:  HTMLElement => CallbackTo[Callback],
    offset:  js.UndefOr[Offset] = js.undefined
  ): Callback =
    payload.nativeSetDragImage.foldMap: nativeSetDragImage =>
      Callback:
        SetCustomNativeDragPreviewRaw.setCustomNativeDragPreview:
          SetCustomNativeDragPreviewArgs(
            args =>
              val cleanup: Callback = render(args.container).runNow()
              () => cleanup.runNow()
            ,
            nativeSetDragImage,
            offset.map(toRaw(payload))
          )

  /** Suppresses the browser's drag preview, call it from `onGenerateDragPreview`. */
  def disableNativeDragPreview[S, T](payload: GenerateDragPreviewPayload[S, T]): Callback =
    payload.nativeSetDragImage.foldMap: nativeSetDragImage =>
      Callback:
        DisableNativeDragPreviewRaw.disableNativeDragPreview:
          DisableNativeDragPreviewArgs(nativeSetDragImage)

/**
 * Custom React drag preview rendered through a portal into the container of the native preview.
 * Pass `onGenerateDragPreview` to a draggable or to a scope, and place `render` in the output.
 */
def useDragPreview[S, T](
  offset: js.UndefOr[DragPreview.Offset] = js.undefined
): HookResult[DragPreview[S, T]] =
  for state <- useState[Option[(HTMLElement, Data[S])]](none)
  yield DragPreview[S, T](
    payload =>
      DragPreview.setCustomNativeDragPreview(
        payload,
        container => state.setState((container, payload.source.data).some).as(state.setState(none)),
        offset
      ),
    state.value.map(_._2),
    state.value.map(_._1)
  )
