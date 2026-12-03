// Copyright (c) 2016-2026 Association of Universities for Research in Astronomy, Inc. (AURA)
// For license information see LICENSE or https://opensource.org/licenses/BSD-3-Clause

package lucuma.react.pragmaticdnd

/** When `useDragAndDropScope` refreshes `DragAndDropScope.dragOver`. */
enum DragOverUpdates:
  /** On every `onDrag` (each pointer move), re-rendering the owner constantly. */
  case OnDrag

  /** On drag start and `onDropTargetChange` only. */
  case OnDropTargetChange
