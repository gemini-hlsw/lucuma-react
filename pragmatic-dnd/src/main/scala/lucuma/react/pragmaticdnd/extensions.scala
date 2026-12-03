// Copyright (c) 2016-2026 Association of Universities for Research in Astronomy, Inc. (AURA)
// For license information see LICENSE or https://opensource.org/licenses/BSD-3-Clause

package lucuma.react.pragmaticdnd

import japgolly.scalajs.react.*
import japgolly.scalajs.react.vdom.TagOf
import lucuma.react.pragmaticdnd.facade.*
import lucuma.react.pragmaticdnd.facade.BaseEventPayload
import org.scalajs.dom.Element
import org.scalajs.dom.HTMLElement

import scalajs.js

extension (tag: TagOf[HTMLElement])
  def draggable[S, T](
    canDrag:               js.UndefOr[DraggableGetFeedbackArgs => Boolean] = js.undefined,
    getInitialData:        js.UndefOr[DraggableGetFeedbackArgs => Data[S]] = js.undefined,
    onGenerateDragPreview: js.UndefOr[GenerateDragPreviewPayload[S, T] => Callback] = js.undefined,
    onDragStart:           js.UndefOr[BaseEventPayload[S, T] => Callback] = js.undefined,
    onDrag:                js.UndefOr[BaseEventPayload[S, T] => Callback] = js.undefined,
    onDropTargetChange:    js.UndefOr[BaseEventPayload[S, T] => Callback] = js.undefined,
    onDrop:                js.UndefOr[BaseEventPayload[S, T] => Callback] = js.undefined
  ): Draggable[S, T] =
    Draggable[S, T](
      tag,
      canDrag,
      getInitialData,
      onGenerateDragPreview,
      onDragStart,
      onDrag,
      onDropTargetChange,
      onDrop
    )

  def dropTarget[S, T](
    getData:               js.UndefOr[DropTargetGetFeedbackArgs[S] => Data[T]] = js.undefined,
    canDrop:               js.UndefOr[DropTargetGetFeedbackArgs[S] => Boolean] = js.undefined,
    getIsSticky:           js.UndefOr[DropTargetGetFeedbackArgs[S] => Boolean] = js.undefined,
    onGenerateDragPreview: js.UndefOr[DropTargetGenerateDragPreviewPayload[S, T] => Callback] =
      js.undefined,
    onDragStart:           js.UndefOr[DropTargetEventPayload[S, T] => Callback] = js.undefined,
    onDrag:                js.UndefOr[DropTargetEventPayload[S, T] => Callback] = js.undefined,
    onDropTargetChange:    js.UndefOr[DropTargetEventPayload[S, T] => Callback] = js.undefined,
    onDrop:                js.UndefOr[DropTargetEventPayload[S, T] => Callback] = js.undefined,
    onDragEnter:           js.UndefOr[DropTargetEventPayload[S, T] => Callback] = js.undefined,
    onDragLeave:           js.UndefOr[DropTargetEventPayload[S, T] => Callback] = js.undefined
  ): DropTarget[S, T] =
    DropTarget[S, T](
      tag,
      getData,
      canDrop,
      getIsSticky,
      onGenerateDragPreview,
      onDragStart,
      onDrag,
      onDropTargetChange,
      onDrop,
      onDragEnter,
      onDragLeave
    )

extension [S, T](payload: GenerateDragPreviewPayload[S, T])
  /** The native `setDragImage`, absent when the browser does not provide it. */
  def nativeSetDragImage: Option[NativeSetDragImage] =
    Option(payload.nativeSetDragImageRaw)

extension [D](data: Data[D])
  def attachClosestEdge(element: Element, input: Input, allowedEdges: List[Edge]): Data[D] =
    AttachClosestEdgeRaw.attachClosestEdge(
      data,
      AttachClosestEdgeArgs(element, input, allowedEdges)
    )

  def attachClosestEdge[S](args: DropTargetGetFeedbackArgs[S], allowedEdges: List[Edge]): Data[D] =
    attachClosestEdge(args.element, args.input, allowedEdges)

  def extractClosestEdge: Option[Edge] =
    Option(ExtractClosestEdgeRaw.extractClosestEdge(data))

  def attachInstruction(
    operations: Operations,
    element:    Element,
    input:      Input,
    axis:       Axis
  ): Data[D] =
    ListItemRaw.attachInstruction(data, AttachInstructionArgs(operations, element, input, axis))

  def attachInstruction(
    operations: Operations,
    element:    Element,
    input:      Input
  ): Data[D] =
    attachInstruction(operations, element, input, Axis.Vertical)

  def attachInstruction[S](
    args:       DropTargetGetFeedbackArgs[S],
    operations: Operations,
    axis:       Axis = Axis.Vertical
  ): Data[D] =
    attachInstruction(operations, args.element, args.input, axis)

  def extractInstruction: Option[Instruction] =
    Option(ListItemRaw.extractInstruction(data))

extension (axis: Axes)
  def edges: List[Edge] =
    axis match
      case Axes.Vertical   => List(Edge.Top, Edge.Bottom)
      case Axes.Horizontal => List(Edge.Left, Edge.Right)
      case Axes.All        => List(Edge.Top, Edge.Bottom, Edge.Left, Edge.Right)
