// Copyright (c) 2016-2026 Association of Universities for Research in Astronomy, Inc. (AURA)
// For license information see LICENSE or https://opensource.org/licenses/BSD-3-Clause

package lucuma.react.pragmaticdnd

import cats.Eq
import cats.syntax.all.*
import japgolly.scalajs.react.feature.Context
import lucuma.react.pragmaticdnd.facade.DropTargetRecord

final case class DragAndDropScope[S, T](
  context:  Context.Provided[DragAndDropContext],
  dragging: Option[Data[S]],
  dragOver: List[DropTargetRecord[T]]
):
  def isDragging: Boolean = dragging.isDefined

  def draggingValue: Option[S] = dragging.map(_.value)

  /** Data of the innermost drop target being dragged over, when targets are nested. */
  def dragOverInnermost: Option[Data[T]] = dragOver.headOption.map(_.data)

  /** Innermost target's data when `f` holds for the dragged value and the target's value. */
  def dragOverWhere(f: (S, T) => Boolean): Option[Data[T]] =
    for
      source <- dragging
      target <- dragOverInnermost
      if f(source.value, target.value)
    yield target

  def isDraggingOver(target: T)(using Eq[T]): Boolean =
    dragOverInnermost.exists(_.value === target)

  def isDraggingOverWhere(f: (S, T) => Boolean): Boolean =
    dragOverWhere(f).isDefined
